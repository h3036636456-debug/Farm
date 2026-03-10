package com.farm.repository;

import com.farm.entity.WeatherEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WeatherEventRepository extends JpaRepository<WeatherEvent, Long> {

    Optional<WeatherEvent> findFirstByUser_IdOrderByStartedAtDesc(Long userId);

    List<WeatherEvent> findAllByUser_Id(Long userId);
}

