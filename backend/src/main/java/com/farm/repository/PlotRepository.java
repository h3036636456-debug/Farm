package com.farm.repository;

import com.farm.entity.Plot;
import com.farm.entity.enums.PlotStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlotRepository extends JpaRepository<Plot, Long> {

    List<Plot> findAllByUser_IdOrderByPlotIndexAsc(Long userId);

    Optional<Plot> findByUser_IdAndPlotIndex(Long userId, Integer plotIndex);

    List<Plot> findAllByUser_IdAndStatus(Long userId, PlotStatus status);

    List<Plot> findAllByStatus(PlotStatus status);
}

