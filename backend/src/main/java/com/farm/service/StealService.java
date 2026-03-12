package com.farm.service;

import com.farm.dto.StealResponse;
import com.farm.entity.CropConfig;
import com.farm.entity.Plot;
import com.farm.entity.StealLog;
import com.farm.entity.User;
import com.farm.entity.enums.PlotStatus;
import com.farm.repository.PlotRepository;
import com.farm.repository.StealLogRepository;
import com.farm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Random;

@Service
public class StealService {

    private static final int DAILY_STEAL_LIMIT = 30;

    private final FriendService friendService;
    private final PlotRepository plotRepository;
    private final StealLogRepository stealLogRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final Random random = new Random();

    public StealService(FriendService friendService, PlotRepository plotRepository,
                        StealLogRepository stealLogRepository, UserRepository userRepository,
                        UserService userService) {
        this.friendService = friendService;
        this.plotRepository = plotRepository;
        this.stealLogRepository = stealLogRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Transactional
    public StealResponse steal(Long stealerId, Long victimId, Integer plotIndex) {
        if (stealerId.equals(victimId)) {
            throw new RuntimeException("不能偷自己的菜");
        }
        if (!friendService.areFriends(stealerId, victimId)) {
            throw new RuntimeException("只能偷好友的菜");
        }

        long todaySteals = stealLogRepository.countByStealer_IdAndVictim_IdAndStealDate(
                stealerId, victimId, LocalDate.now());
        if (todaySteals >= DAILY_STEAL_LIMIT) {
            throw new RuntimeException("今日对该好友偷菜次数已达上限");
        }

        Plot plot = plotRepository.findByUser_IdAndPlotIndex(victimId, plotIndex)
                .orElseThrow(() -> new RuntimeException("地块不存在"));

        if (plot.getStatus() != PlotStatus.MATURE) {
            throw new RuntimeException("作物未成熟，无法偷取");
        }

        CropConfig crop = plot.getCropConfig();
        double stealPercent = 0.10 + random.nextDouble() * 0.10;
        int amount = Math.max(1, (int) Math.round(crop.getHarvestCoins() * stealPercent));

        User stealer = userService.getUserById(stealerId);
        stealer.setFarmCoins(stealer.getFarmCoins() + amount);
        userRepository.save(stealer);

        User victim = userService.getUserById(victimId);

        stealLogRepository.save(StealLog.builder()
                .stealer(stealer)
                .victim(victim)
                .plot(plot)
                .cropName(crop.getName())
                .amountStolen(amount)
                .build());

        return StealResponse.builder()
                .cropName(crop.getName())
                .amountStolen(amount)
                .build();
    }
}
