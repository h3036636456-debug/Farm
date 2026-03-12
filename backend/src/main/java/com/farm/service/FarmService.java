package com.farm.service;

import com.farm.dto.BlessResponse;
import com.farm.dto.HarvestResponse;
import com.farm.dto.PlantRequest;
import com.farm.dto.PlotResponse;
import com.farm.entity.BlessingLog;
import com.farm.entity.CropConfig;
import com.farm.entity.FarmLevelConfig;
import com.farm.entity.Plot;
import com.farm.entity.User;
import com.farm.entity.enums.CropQuality;
import com.farm.entity.enums.CropType;
import com.farm.entity.enums.PlotStatus;
import com.farm.entity.enums.SoilType;
import com.farm.repository.BlessingLogRepository;
import com.farm.repository.CropConfigRepository;
import com.farm.repository.FarmLevelConfigRepository;
import com.farm.repository.PlotRepository;
import com.farm.repository.StealLogRepository;
import com.farm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class FarmService {

    private static final int TOTAL_PLOTS = 30;
    private static final int WATER_COOLDOWN_MINUTES = 5;
    private static final ZoneId CHINA_ZONE = ZoneId.of("Asia/Shanghai");

    private final PlotRepository plotRepository;
    private final CropConfigRepository cropConfigRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final WeatherService weatherService;
    private final FarmLevelConfigRepository farmLevelConfigRepository;
    private final BlessingLogRepository blessingLogRepository;
    private final StealLogRepository stealLogRepository;
    private final Random random = new Random();

    public FarmService(PlotRepository plotRepository, CropConfigRepository cropConfigRepository,
                       UserRepository userRepository, UserService userService,
                       WeatherService weatherService, FarmLevelConfigRepository farmLevelConfigRepository,
                       BlessingLogRepository blessingLogRepository, StealLogRepository stealLogRepository) {
        this.plotRepository = plotRepository;
        this.cropConfigRepository = cropConfigRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.weatherService = weatherService;
        this.farmLevelConfigRepository = farmLevelConfigRepository;
        this.blessingLogRepository = blessingLogRepository;
        this.stealLogRepository = stealLogRepository;
    }

    @Transactional
    public List<PlotResponse> getPlots(Long userId) {
        User user = userService.getUserById(userId);
        List<Plot> plots = plotRepository.findAllByUser_IdOrderByPlotIndexAsc(userId);

        if (plots.isEmpty()) {
            plots = initializePlots(user);
        }

        updateUnlockStatus(plots, user.getFarmLevel());
        boolean thunderActive = weatherService.isThunderActive(userId);

        for (Plot plot : plots) {
            checkAndUpdateMaturity(plot, thunderActive);
        }

        return plots.stream()
                .map(p -> toPlotResponse(p, thunderActive))
                .collect(Collectors.toList());
    }

    @Transactional
    public void plant(Long userId, PlantRequest request) {
        User user = userService.getUserById(userId);
        Plot plot = getPlotForUser(userId, request.getPlotIndex());

        if (!plot.getUnlocked()) {
            throw new RuntimeException("地块未解锁");
        }
        if (plot.getStatus() != PlotStatus.EMPTY && plot.getStatus() != PlotStatus.WITHERED) {
            throw new RuntimeException("地块不为空");
        }

        CropConfig crop = cropConfigRepository.findById(request.getCropConfigId())
                .orElseThrow(() -> new RuntimeException("作物不存在"));

        if (user.getFarmLevel() < crop.getLevelRequired()) {
            throw new RuntimeException("农场等级不足");
        }
        if (user.getFarmCoins() < crop.getSeedCost()) {
            throw new RuntimeException("金币不足");
        }

        user.setFarmCoins(user.getFarmCoins() - crop.getSeedCost());
        userRepository.save(user);

        boolean stormActive = weatherService.isStormActive(userId);
        CropQuality quality = determineQuality(stormActive);

        plot.setCropConfig(crop);
        plot.setCropQuality(quality);
        plot.setPlantedAt(LocalDateTime.now());
        plot.setLastWateredAt(null);
        plot.setWaterCount(0);
        plot.setStatus(PlotStatus.GROWING);
        plotRepository.save(plot);
    }

    @Transactional
    public void water(Long userId, Integer plotIndex) {
        Plot plot = getPlotForUser(userId, plotIndex);

        if (plot.getStatus() != PlotStatus.GROWING) {
            throw new RuntimeException("当前状态不可浇水");
        }

        if (plot.getLastWateredAt() != null
                && plot.getLastWateredAt().plusMinutes(WATER_COOLDOWN_MINUTES).isAfter(LocalDateTime.now())) {
            throw new RuntimeException("浇水冷却中");
        }

        plot.setWaterCount(plot.getWaterCount() + 1);
        plot.setLastWateredAt(LocalDateTime.now());
        plotRepository.save(plot);
    }

    @Transactional
    public HarvestResponse harvest(Long userId, Integer plotIndex) {
        User user = userService.getUserById(userId);
        Plot plot = getPlotForUser(userId, plotIndex);

        boolean thunderActive = weatherService.isThunderActive(userId);
        checkAndUpdateMaturity(plot, thunderActive);

        if (plot.getStatus() != PlotStatus.MATURE) {
            throw new RuntimeException("作物未成熟");
        }

        CropConfig crop = plot.getCropConfig();

        double coinMultiplier = getCropTypeCoinMultiplier(crop.getCropType())
                * getQualityMultiplier(plot.getCropQuality())
                * getSoilMultiplier(plot.getSoilType())
                * weatherService.getCoinWeatherMultiplier(userId)
                * getWeekendMultiplier(crop.getCropType());

        long finalCoins = Math.round(crop.getHarvestCoins() * coinMultiplier);

        if (plot.getPlantedAt() != null) {
            long stolen = stealLogRepository.sumStolenSince(plot.getId(), plot.getPlantedAt());
            finalCoins = Math.max(0, finalCoins - stolen);
        }

        double expMultiplier = getCropTypeExpMultiplier(crop.getCropType())
                * getQualityMultiplier(plot.getCropQuality())
                * getSoilMultiplier(plot.getSoilType())
                * weatherService.getExpWeatherMultiplier(userId);

        long finalExp = Math.round(crop.getHarvestExp() * expMultiplier);

        user.setFarmCoins(user.getFarmCoins() + finalCoins);
        userRepository.save(user);
        userService.addExpAndCheckLevelUp(user, finalExp);

        String cropName = crop.getName();
        String quality = plot.getCropQuality().getValue();

        resetPlot(plot);

        return HarvestResponse.builder()
                .coins(finalCoins)
                .exp(finalExp)
                .cropName(cropName)
                .cropQuality(quality)
                .build();
    }

    @Transactional
    public void till(Long userId, Integer plotIndex) {
        User user = userService.getUserById(userId);
        Plot plot = getPlotForUser(userId, plotIndex);

        if (!plot.getUnlocked()) {
            throw new RuntimeException("地块未解锁");
        }
        if (plot.getStatus() != PlotStatus.EMPTY) {
            throw new RuntimeException("地块必须为空才能耕地");
        }

        FarmLevelConfig config = farmLevelConfigRepository
                .findFirstByLevelLessThanEqualOrderByLevelDesc(user.getFarmLevel())
                .orElse(null);

        switch (plot.getSoilType()) {
            case YELLOW:
                if (config == null || !config.getUnlockTillageBlack()) {
                    throw new RuntimeException("农场等级不足，无法耕黑土地");
                }
                plot.setSoilType(SoilType.BLACK);
                break;
            case BLACK:
                if (config == null || !config.getUnlockTillageRed()) {
                    throw new RuntimeException("农场等级不足，无法耕红土地");
                }
                plot.setSoilType(SoilType.RED);
                break;
            case RED:
                throw new RuntimeException("土地已是最高品质");
            default:
                throw new RuntimeException("未知土地类型");
        }
        plotRepository.save(plot);
    }

    @Transactional
    public BlessResponse bless(Long userId, Integer plotIndex) {
        User user = userService.getUserById(userId);
        userService.resetBlessingIfNeeded(user);

        if (user.getBlessingCount() <= 0) {
            throw new RuntimeException("今日祈福次数已用完");
        }

        Plot plot = getPlotForUser(userId, plotIndex);
        if (plot.getStatus() != PlotStatus.GROWING && plot.getStatus() != PlotStatus.MATURE) {
            throw new RuntimeException("该地块没有作物可祈福");
        }

        CropQuality oldQuality = plot.getCropQuality();
        CropQuality newQuality = oldQuality;
        boolean success = false;

        if (oldQuality != CropQuality.COLORFUL) {
            if (random.nextDouble() < 0.05) {
                newQuality = CropQuality.COLORFUL;
                success = true;
            } else if (oldQuality == CropQuality.NORMAL && random.nextDouble() < 0.15) {
                newQuality = CropQuality.GOLDEN;
                success = true;
            }
        }

        if (success) {
            plot.setCropQuality(newQuality);
            plotRepository.save(plot);
        }

        user.setBlessingCount(user.getBlessingCount() - 1);
        userRepository.save(user);

        blessingLogRepository.save(BlessingLog.builder()
                .user(user)
                .plot(plot)
                .oldQuality(oldQuality)
                .newQuality(newQuality)
                .success(success)
                .build());

        return BlessResponse.builder()
                .oldQuality(oldQuality.getValue())
                .newQuality(newQuality.getValue())
                .success(success)
                .remainingCount(user.getBlessingCount())
                .build();
    }

    // --- private helpers ---

    private List<Plot> initializePlots(User user) {
        int unlocked = getUnlockedPlotCount(user.getFarmLevel());
        List<Plot> plots = new ArrayList<>();
        for (int i = 0; i < TOTAL_PLOTS; i++) {
            Plot plot = Plot.builder()
                    .user(user)
                    .plotIndex(i)
                    .unlocked(i < unlocked)
                    .build();
            plots.add(plotRepository.save(plot));
        }
        return plots;
    }

    private void updateUnlockStatus(List<Plot> plots, int farmLevel) {
        int unlocked = getUnlockedPlotCount(farmLevel);
        for (Plot plot : plots) {
            if (plot.getPlotIndex() < unlocked && !plot.getUnlocked()) {
                plot.setUnlocked(true);
                plotRepository.save(plot);
            }
        }
    }

    private int getUnlockedPlotCount(int farmLevel) {
        return farmLevelConfigRepository.findFirstByLevelLessThanEqualOrderByLevelDesc(farmLevel)
                .map(FarmLevelConfig::getPlotsUnlocked)
                .orElseGet(() -> {
                    if (farmLevel >= 50) return 30;
                    if (farmLevel >= 40) return 28;
                    if (farmLevel >= 30) return 25;
                    if (farmLevel >= 20) return 20;
                    if (farmLevel >= 15) return 15;
                    if (farmLevel >= 10) return 10;
                    if (farmLevel >= 5) return 6;
                    return 4;
                });
    }

    private Plot getPlotForUser(Long userId, Integer plotIndex) {
        return plotRepository.findByUser_IdAndPlotIndex(userId, plotIndex)
                .orElseThrow(() -> new RuntimeException("地块不存在"));
    }

    private void checkAndUpdateMaturity(Plot plot, boolean thunderActive) {
        if (plot.getStatus() != PlotStatus.GROWING) return;
        LocalDateTime matureAt = calculateMatureAt(plot, thunderActive);
        if (matureAt != null && LocalDateTime.now().isAfter(matureAt)) {
            plot.setStatus(PlotStatus.MATURE);
            plotRepository.save(plot);
        }
    }

    private LocalDateTime calculateMatureAt(Plot plot, boolean thunderActive) {
        if (plot.getCropConfig() == null || plot.getPlantedAt() == null) return null;
        int baseMins = plot.getCropConfig().getBaseMatureMinutes();
        double reductionMins = 0;
        if (plot.getWaterCount() >= 1) {
            reductionMins += baseMins * 0.15;
            reductionMins += (plot.getWaterCount() - 1) * baseMins * 0.01;
        }
        if (thunderActive) {
            reductionMins += baseMins * 0.15;
        }
        long actualMins = Math.max(1, Math.round(baseMins - reductionMins));
        return plot.getPlantedAt().plusMinutes(actualMins);
    }

    private CropQuality determineQuality(boolean stormActive) {
        double colorfulChance = stormActive ? 0.10 : 0.02;
        double goldenChance = stormActive ? 0.25 : 0.08;
        if (random.nextDouble() < colorfulChance) return CropQuality.COLORFUL;
        if (random.nextDouble() < goldenChance) return CropQuality.GOLDEN;
        return CropQuality.NORMAL;
    }

    private void resetPlot(Plot plot) {
        plot.setCropConfig(null);
        plot.setCropQuality(CropQuality.NORMAL);
        plot.setPlantedAt(null);
        plot.setLastWateredAt(null);
        plot.setWaterCount(0);
        plot.setStatus(PlotStatus.EMPTY);
        plotRepository.save(plot);
    }

    private double getCropTypeCoinMultiplier(CropType type) {
        if (type == null) return 1.0;
        switch (type) {
            case HIGH_COINS: return 1.4;
            case HIGH_EXP: return 0.75;
            default: return 1.0;
        }
    }

    private double getCropTypeExpMultiplier(CropType type) {
        if (type == null) return 1.0;
        switch (type) {
            case HIGH_EXP: return 1.4;
            case HIGH_COINS: return 0.75;
            default: return 1.0;
        }
    }

    private double getQualityMultiplier(CropQuality quality) {
        if (quality == null) return 1.0;
        switch (quality) {
            case GOLDEN: return 2.0;
            case COLORFUL: return 4.5;
            default: return 1.0;
        }
    }

    private double getSoilMultiplier(SoilType soil) {
        if (soil == null) return 1.0;
        switch (soil) {
            case BLACK: return 1.2;
            case RED: return 1.4;
            default: return 1.0;
        }
    }

    private double getWeekendMultiplier(CropType cropType) {
        if (cropType != CropType.HIGH_COINS) return 1.0;
        DayOfWeek day = LocalDate.now(CHINA_ZONE).getDayOfWeek();
        return (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) ? 2.0 : 1.0;
    }

    private PlotResponse toPlotResponse(Plot plot, boolean thunderActive) {
        LocalDateTime matureAt = calculateMatureAt(plot, thunderActive);
        boolean canWater = plot.getStatus() == PlotStatus.GROWING
                && (plot.getLastWateredAt() == null
                    || plot.getLastWateredAt().plusMinutes(WATER_COOLDOWN_MINUTES).isBefore(LocalDateTime.now()));

        return PlotResponse.builder()
                .id(plot.getId())
                .plotIndex(plot.getPlotIndex())
                .unlocked(plot.getUnlocked())
                .soilType(plot.getSoilType().getValue())
                .cropConfigId(plot.getCropConfig() != null ? plot.getCropConfig().getId() : null)
                .cropName(plot.getCropConfig() != null ? plot.getCropConfig().getName() : null)
                .cropQuality(plot.getCropQuality().getValue())
                .status(plot.getStatus().getValue())
                .plantedAt(plot.getPlantedAt())
                .lastWateredAt(plot.getLastWateredAt())
                .waterCount(plot.getWaterCount())
                .matureAt(matureAt)
                .canWater(canWater)
                .build();
    }
}
