package com.chaukas.monitor;

import com.chaukas.auth.CurrentUserProvider;
import com.chaukas.exception.InvalidInputException;
import com.chaukas.monitor.dto.CreateMonitorRequest;
import com.chaukas.monitor.dto.MonitorResponse;
import com.chaukas.monitor.model.Monitor;
import com.chaukas.monitor.model.MonitorConfig;
import com.chaukas.user.UserRepository;
import com.chaukas.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonitorService {
    private final MonitorRepository monitorRepository;
    private final MonitorConfigRepository monitorConfigRepository;
    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;

    @Transactional
    public MonitorResponse createMonitor(CreateMonitorRequest createMonitorRequest) {
        User user = userRepository
                .findById(currentUserProvider.getCurrentUserId())
                .orElseThrow();
        if (createMonitorRequest.timeoutInMillis() >= Math.multiplyExact(createMonitorRequest.checkIntervalInSeconds(), 1000L)) {
            throw new InvalidInputException("timeoutInMillis should be less than (checkIntervalInSeconds * 1000)");
        }

        Monitor monitor = monitorRepository.save(
                new Monitor(user, MonitorStatus.NEW, 0)
        );
        MonitorConfig config = monitorConfigRepository.save(
                new MonitorConfig(monitor,
                        1,
                        createMonitorRequest.name(),
                        createMonitorRequest.url(),
                        createMonitorRequest.expectedStatusCode(),
                        createMonitorRequest.timeoutInMillis(),
                        Math.multiplyExact(createMonitorRequest.checkIntervalInSeconds(), 1000L),
                        createMonitorRequest.failureThreshold(),
                        createMonitorRequest.reminderAfterFailures()
                )
        );
        monitor.setCurrentConfig(config);
        monitor.setEnabled(false);
        monitor = monitorRepository.save(monitor);
        monitorRepository.flush(); // Synchronizes pending entity changes in app with the database
        MonitorResponse response =
                new MonitorResponse(
                        monitor.getId(),
                        config.getId(),
                        monitor.getStatus(),
                        monitor.getConsecutiveFailures(),
                        monitor.isEnabled(),
                        monitor.getCreatedAt(),
                        monitor.getLastUpdatedAt(),
                        monitor.getNextCheckAt(),
                        config.getVersion(),
                        config.getName(),
                        config.getUrl(),
                        config.getExpectedStatusCode(),
                        config.getTimeoutInMillis(),
                        config.getCheckIntervalInMillis() / 1000,
                        config.getFailureThreshold(),
                        config.getReminderAfterFailures()
                );
        log.info("Monitor creation processed: monitorId={}, userId={}", monitor.getId(), user.getId());
        return response;
    }
}
