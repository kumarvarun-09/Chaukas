package com.chaukas.monitor;

import com.chaukas.monitor.model.Monitor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MonitorRepository extends JpaRepository<Monitor, Long> {

    @EntityGraph(attributePaths = "currentConfig")
    Optional<Monitor> findByUser_IdAndId(Long userId, Long monitorId);

    @Query("""
                        SELECT m
                        FROM Monitor m
                        LEFT JOIN FETCH m.currentConfig
                        WHERE m.user.id = :userId
            """)
    List<Monitor> findByUser_Id(@Param("userId") Long userId);

}
