package com.farm.repository;

import com.farm.entity.StealLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface StealLogRepository extends JpaRepository<StealLog, Long> {

    long countByStealer_IdAndVictim_IdAndStealDate(Long stealerId, Long victimId, LocalDate stealDate);

    List<StealLog> findAllByVictim_IdAndStealDate(Long victimId, LocalDate stealDate);

    @Query("SELECT COALESCE(SUM(s.amountStolen), 0) FROM StealLog s WHERE s.plot.id = :plotId AND s.createdAt >= :since")
    long sumStolenSince(@Param("plotId") Long plotId, @Param("since") LocalDateTime since);
}

