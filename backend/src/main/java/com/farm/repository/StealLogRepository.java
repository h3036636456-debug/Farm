package com.farm.repository;

import com.farm.entity.StealLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StealLogRepository extends JpaRepository<StealLog, Long> {

    long countByStealer_IdAndVictim_IdAndStealDate(Long stealerId, Long victimId, LocalDate stealDate);

    List<StealLog> findAllByVictim_IdAndStealDate(Long victimId, LocalDate stealDate);
}

