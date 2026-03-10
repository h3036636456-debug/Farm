package com.farm.repository;

import com.farm.entity.CropConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CropConfigRepository extends JpaRepository<CropConfig, Long> {

    List<CropConfig> findAllByOrderByLevelRequiredAscIdAsc();

    List<CropConfig> findByLevelRequiredLessThanEqualOrderByLevelRequiredAscIdAsc(Integer levelRequired);
}

