package com.farm.controller;

import com.farm.dto.ApiResponse;
import com.farm.dto.WeatherResponse;
import com.farm.entity.WeatherEvent;
import com.farm.service.WeatherService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/current")
    public ApiResponse<WeatherResponse> getCurrentWeather(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Optional<WeatherEvent> active = weatherService.getActiveWeather(userId);
        WeatherResponse response = active.map(w -> WeatherResponse.builder()
                .weatherType(w.getWeatherType().getValue())
                .startedAt(w.getStartedAt())
                .endAt(w.getStartedAt().plusHours(w.getDurationHours()))
                .durationHours(w.getDurationHours())
                .build()
        ).orElse(WeatherResponse.builder().build());
        return ApiResponse.success(response);
    }
}
