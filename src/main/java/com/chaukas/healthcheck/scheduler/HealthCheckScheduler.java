package com.chaukas.healthcheck.scheduler;

import com.chaukas.healthcheck.MonitorClaimService;
import com.chaukas.healthcheck.dto.HealthCheckTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class HealthCheckScheduler {
    private final MonitorClaimService monitorClaimService;

    @Scheduled(fixedRate = 60000)
    void run() {
        log.info("Starting health check scheduler");
        List<HealthCheckTask> healthCheckTaskList = monitorClaimService.
                claimDueMonitors(100);
        log.debug("Claimed {} health-check tasks", healthCheckTaskList.size());
    }
}
