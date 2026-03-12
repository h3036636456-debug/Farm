package com.farm.scheduler;

import com.farm.entity.Plot;
import com.farm.entity.enums.PlotStatus;
import com.farm.repository.PlotRepository;
import com.farm.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class WitherScheduler {

    private static final Logger log = LoggerFactory.getLogger(WitherScheduler.class);
    private static final int WITHER_HOURS = 8;

    private final PlotRepository plotRepository;
    private final WeatherService weatherService;

    public WitherScheduler(PlotRepository plotRepository, WeatherService weatherService) {
        this.plotRepository = plotRepository;
        this.weatherService = weatherService;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void checkWither() {
        List<Plot> growingPlots = plotRepository.findAllByStatus(PlotStatus.GROWING);
        LocalDateTime now = LocalDateTime.now();
        int withered = 0;

        for (Plot plot : growingPlots) {
            if (weatherService.isWaterExempt(plot.getUser().getId())) {
                continue;
            }

            LocalDateTime lastWater = plot.getLastWateredAt();
            if (lastWater == null) {
                lastWater = plot.getPlantedAt();
            }
            if (lastWater == null) {
                continue;
            }

            if (now.isAfter(lastWater.plusHours(WITHER_HOURS))) {
                plot.setStatus(PlotStatus.WITHERED);
                plotRepository.save(plot);
                withered++;
            }
        }

        if (withered > 0) {
            log.info("Withered {} plots", withered);
        }
    }
}
