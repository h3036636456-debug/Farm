package com.farm.config;

import com.farm.entity.CropConfig;
import com.farm.entity.FarmLevelConfig;
import com.farm.entity.enums.CropType;
import com.farm.repository.CropConfigRepository;
import com.farm.repository.FarmLevelConfigRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CropConfigRepository cropConfigRepository;
    private final FarmLevelConfigRepository farmLevelConfigRepository;

    public DataInitializer(CropConfigRepository cropConfigRepository,
                           FarmLevelConfigRepository farmLevelConfigRepository) {
        this.cropConfigRepository = cropConfigRepository;
        this.farmLevelConfigRepository = farmLevelConfigRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (cropConfigRepository.count() == 0) {
            initCropConfigs();
        }
        if (farmLevelConfigRepository.count() == 0) {
            initFarmLevelConfigs();
        }
    }

    private void initCropConfigs() {
        // Base values per time tier: matureMin, seedCost, harvestCoins, harvestExp
        // 1h:  60,   15,   30,   20
        // 6h:  360,  120,  240,  130
        // 12h: 720,  300,  580,  320
        // 16h: 960,  500,  950,  520
        // 32h: 1920, 1200, 2200, 1200
        // Level multipliers: Lv1=1.0, Lv10=1.6, Lv20=2.5, Lv30=4.0, Lv40=6.0, Lv50=10.0

        // --- 1h tier (60 min) ---
        crop("白萝卜",  1,  60,  15,  30,  20, CropType.BALANCED);
        crop("胡萝卜",  1,  60,  15,  30,  20, CropType.HIGH_EXP);
        crop("土豆",    1,  60,  15,  30,  20, CropType.HIGH_COINS);
        crop("草莓",   10,  60,  24,  48,  32, CropType.BALANCED);
        crop("蘑菇",   20,  60,  38,  75,  50, CropType.BALANCED);

        // --- 6h tier (360 min) ---
        crop("白菜",    1, 360, 120, 240, 130, CropType.BALANCED);
        crop("菠菜",    1, 360, 120, 240, 130, CropType.HIGH_EXP);
        crop("番茄",    1, 360, 120, 240, 130, CropType.HIGH_COINS);
        crop("西瓜",   10, 360, 192, 384, 208, CropType.BALANCED);
        crop("辣椒",   10, 360, 192, 384, 208, CropType.HIGH_EXP);
        crop("茄子",   10, 360, 192, 384, 208, CropType.HIGH_COINS);
        crop("葡萄",   20, 360, 300, 600, 325, CropType.BALANCED);
        crop("人参",   30, 360, 480, 960, 520, CropType.BALANCED);

        // --- 12h tier (720 min) ---
        crop("黄瓜",   10, 720, 480,  928, 512, CropType.BALANCED);
        crop("南瓜",   10, 720, 480,  928, 512, CropType.HIGH_EXP);
        crop("冬瓜",   10, 720, 480,  928, 512, CropType.HIGH_COINS);
        crop("芒果",   20, 720, 750, 1450, 800, CropType.BALANCED);
        crop("莲藕",   20, 720, 750, 1450, 800, CropType.HIGH_EXP);
        crop("灵芝",   30, 720, 1200, 2320, 1280, CropType.BALANCED);
        crop("何首乌", 40, 720, 1800, 3480, 1920, CropType.BALANCED);

        // --- 16h tier (960 min) ---
        crop("甘蔗",   20, 960, 1250, 2375, 1300, CropType.BALANCED);
        crop("榴莲",   20, 960, 1250, 2375, 1300, CropType.HIGH_EXP);
        crop("菠萝",   20, 960, 1250, 2375, 1300, CropType.HIGH_COINS);
        crop("雪莲",   30, 960, 2000, 3800, 2080, CropType.BALANCED);
        crop("火龙果", 30, 960, 2000, 3800, 2080, CropType.HIGH_EXP);
        crop("天山雪莲", 40, 960, 3000, 5700, 3120, CropType.BALANCED);
        crop("万年人参", 50, 960, 5000, 9500, 5200, CropType.BALANCED);

        // --- 32h tier (1920 min) ---
        crop("千年灵芝", 40, 1920, 7200, 13200, 7200, CropType.BALANCED);
        crop("仙桃",    50, 1920, 12000, 22000, 12000, CropType.BALANCED);
        crop("龙涎草",  50, 1920, 12000, 22000, 12000, CropType.HIGH_COINS);
    }

    private void crop(String name, int level, int matureMin, int seedCost,
                      int harvestCoins, int harvestExp, CropType type) {
        cropConfigRepository.save(CropConfig.builder()
                .name(name)
                .levelRequired(level)
                .baseMatureMinutes(matureMin)
                .seedCost(seedCost)
                .harvestCoins(harvestCoins)
                .harvestExp(harvestExp)
                .cropType(type)
                .build());
    }

    private void initFarmLevelConfigs() {
        for (int level = 1; level <= 50; level++) {
            long expRequired = Math.round(150 * Math.pow(level, 1.7));
            int plotsUnlocked = calcPlotsUnlocked(level);
            boolean unlockBlack = level >= 10;
            boolean unlockRed = level >= 20;

            farmLevelConfigRepository.save(FarmLevelConfig.builder()
                    .level(level)
                    .expRequired(expRequired)
                    .plotsUnlocked(plotsUnlocked)
                    .unlockTillageBlack(unlockBlack)
                    .unlockTillageRed(unlockRed)
                    .build());
        }
    }

    private int calcPlotsUnlocked(int level) {
        if (level >= 50) return 30;
        if (level >= 40) return 28;
        if (level >= 30) return 25;
        if (level >= 20) return 20;
        if (level >= 15) return 15;
        if (level >= 10) return 10;
        if (level >= 5) return 6;
        return 4;
    }
}
