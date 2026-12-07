package com.chaukas.healthcheck;

import com.chaukas.exception.InvalidInputException;
import com.chaukas.healthcheck.dto.HealthCheckTask;
import com.chaukas.monitor.MonitorRepository;
import com.chaukas.monitor.model.MonitorConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitorClaimService {
    private final MonitorRepository monitorRepository;

    @Transactional
    public List<HealthCheckTask> claimDueMonitors(Integer batchSize) {
        if (batchSize < 0) {
            throw new InvalidInputException("batchSize should be greater than 0");
        }
        final Instant now = Instant.now();
        List<HealthCheckTask> healthCheckTasks = monitorRepository
                .getMonitorsEligibleForCheck(now, batchSize)
                .stream()
                .map(monitor -> {
                            MonitorConfig config = monitor.getCurrentConfig();
                            Instant nextCheckAt = monitor.getNextCheckAt();
                            HealthCheckTask task = new HealthCheckTask(monitor.getId(),
                                    config.getId(),
                                    config.getUrl(),
                                    config.getExpectedStatusCode(),
                                    config.getTimeoutInMillis(),
                                    nextCheckAt);
                            monitor.setNextCheckAt(now.plusMillis(monitor.getCurrentConfig().getCheckIntervalInMillis()));
                            return task;
                        }
                )
                .toList();
        log.debug(String.valueOf(healthCheckTasks));
        return healthCheckTasks;
    }
}
