package com.farm.repository;

import com.farm.entity.FarmLevelConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FarmLevelConfigRepository extends JpaRepository<FarmLevelConfig, Integer> {

    Optional<FarmLevelConfig> findFirstByLevelLessThanEqualOrderByLevelDesc(Integer level);
}

