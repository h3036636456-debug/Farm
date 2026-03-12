package com.farm.scheduler;

import com.farm.entity.User;
import com.farm.entity.WeatherEvent;
import com.farm.entity.enums.WeatherType;
import com.farm.repository.UserRepository;
import com.farm.repository.WeatherEventRepository;
import com.farm.service.WeatherService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@Component
public class WeatherScheduler {

    private static final Logger log = LoggerFactory.getLogger(WeatherScheduler.class);
    private static final double WEATHER_TRIGGER_CHANCE = 0.15;

    private final UserRepository userRepository;
    private final WeatherEventRepository weatherEventRepository;
    private final WeatherService weatherService;
    private final Random random = new Random();

    public WeatherScheduler(UserRepository userRepository, WeatherEventRepository weatherEventRepository,
                            WeatherService weatherService) {
        this.userRepository = userRepository;
        this.weatherEventRepository = weatherEventRepository;
        this.weatherService = weatherService;
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void generateWeather() {
        List<User> users = userRepository.findAll();
        WeatherType[] types = WeatherType.values();
        int generated = 0;

        for (User user : users) {
            if (weatherService.getActiveWeather(user.getId()).isPresent()) {
                continue;
            }

            if (random.nextDouble() < WEATHER_TRIGGER_CHANCE) {
                WeatherType type = types[random.nextInt(types.length)];
                int duration = 1 + random.nextInt(8);

                weatherEventRepository.save(WeatherEvent.builder()
                        .user(user)
                        .weatherType(type)
                        .startedAt(LocalDateTime.now())
                        .durationHours(duration)
                        .build());
                generated++;
            }
        }

        if (generated > 0) {
            log.info("Generated weather for {} users", generated);
        }
    }
}
