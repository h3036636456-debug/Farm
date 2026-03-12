package com.farm.service;

import com.farm.entity.WeatherEvent;
import com.farm.entity.enums.WeatherType;
import com.farm.repository.WeatherEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class WeatherService {

    private final WeatherEventRepository weatherEventRepository;

    public WeatherService(WeatherEventRepository weatherEventRepository) {
        this.weatherEventRepository = weatherEventRepository;
    }

    public Optional<WeatherEvent> getActiveWeather(Long userId) {
        return weatherEventRepository.findFirstByUser_IdOrderByStartedAtDesc(userId)
                .filter(w -> w.getStartedAt().plusHours(w.getDurationHours()).isAfter(LocalDateTime.now()));
    }

    public boolean isThunderActive(Long userId) {
        return getActiveWeather(userId)
                .map(w -> w.getWeatherType() == WeatherType.THUNDER)
                .orElse(false);
    }

    public boolean isStormActive(Long userId) {
        return getActiveWeather(userId)
                .map(w -> w.getWeatherType() == WeatherType.STORM)
                .orElse(false);
    }

    public boolean isWaterExempt(Long userId) {
        return getActiveWeather(userId)
                .map(w -> w.getWeatherType() == WeatherType.STORM || w.getWeatherType() == WeatherType.THUNDER)
                .orElse(false);
    }

    public double getCoinWeatherMultiplier(Long userId) {
        return getActiveWeather(userId)
                .map(w -> {
                    switch (w.getWeatherType()) {
                        case BLIZZARD: return 1.15;
                        case DROUGHT: return 0.85;
                        default: return 1.0;
                    }
                }).orElse(1.0);
    }

    public double getExpWeatherMultiplier(Long userId) {
        return getActiveWeather(userId)
                .map(w -> {
                    switch (w.getWeatherType()) {
                        case BLIZZARD:
                        case DROUGHT:
                            return 1.15;
                        default: return 1.0;
                    }
                }).orElse(1.0);
    }
}
