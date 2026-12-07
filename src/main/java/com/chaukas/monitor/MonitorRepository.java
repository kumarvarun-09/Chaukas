package com.chaukas.monitor;

import com.chaukas.monitor.model.Monitor;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {

    @EntityGraph(attributePaths = "currentConfig")
    Optional<Monitor> findByUser_IdAndId(Long userId, Long monitorId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
        //  Pessimistic Locking
    Optional<Monitor> findForUpdateByUser_IdAndId(Long userId, Long monitorId);

    @Query("""
                        SELECT m
                        FROM Monitor m
                        LEFT JOIN FETCH m.currentConfig
                        WHERE m.user.id = :userId
            """)
    List<Monitor> findByUser_Id(@Param("userId") Long userId);

    @Query("""
                        SELECT m.enabled
                        FROM Monitor m
                        WHERE m.id = :monitorId
                        AND m.user.id = :userId
            """)
    Boolean isMonitorEnabled(@Param("monitorId") Long monitorId,
                             @Param("userId") Long userId);

    @Modifying
    @Query("""
                        UPDATE Monitor m
                        SET m.enabled = :enable,
                        m.lastUpdatedAt = :lastUpdatedAt,
                        m.nextCheckAt = :nextCheckAt
                        WHERE m.id = :monitorId
                        AND m.user.id = :userId
                        AND m.enabled <> :enable
            """)
    int enableDisableMonitor(@Param("monitorId") Long monitorId,
                             @Param("userId") Long userId,
                             @Param("enable") Boolean enable,
                             @Param("lastUpdatedAt") Instant lastUpdatedAt,
                             @Param("nextCheckAt") Instant nextCheckAt);

    @Query(value = """
            SELECT m.* FROM monitor m WHERE enabled = true
            AND  next_check_at <= :timestamp
            ORDER BY next_check_at ASC, id ASC
            FETCH FIRST :limit ROWS ONLY
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Monitor> getMonitorsEligibleForCheck(@Param("timestamp") Instant timestamp,
                                              @Param("limit") Integer limit);

    Boolean existsByUser_IdAndId(Long userId, Long monitorId);

}
