package com.chaukas.monitor;

import com.chaukas.monitor.model.Monitor;
import com.chaukas.monitor.model.MonitorConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonitorConfigRepository extends JpaRepository<MonitorConfig, Long> {
    Optional<MonitorConfig> findByMonitor_IdOrderByVersionDesc(Long monitorId);

    Optional<?> findAllByMonitor_Id(Long monitorId);
}
