package com.farm.repository;

import com.farm.entity.BlessingLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BlessingLogRepository extends JpaRepository<BlessingLog, Long> {

    List<BlessingLog> findAllByUser_IdAndCreatedAtBetween(Long userId, LocalDateTime startTime, LocalDateTime endTime);
}

