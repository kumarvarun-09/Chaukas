package com.chaukas.monitor;

import com.chaukas.auth.CurrentUserProvider;
import com.chaukas.dto.APIResponse;
import com.chaukas.exception.InvalidInputException;
import com.chaukas.monitor.dto.CreateMonitorRequest;
import com.chaukas.monitor.dto.EnableDisableMonitorRequest;
import com.chaukas.monitor.dto.MonitorResponse;
import com.chaukas.monitor.dto.UpdateMonitorRequest;
import com.chaukas.monitor.model.Monitor;
import com.chaukas.monitor.model.MonitorConfig;
import com.chaukas.user.UserRepository;
import com.chaukas.user.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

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
                this.createNewMonitorConfig(monitor, createMonitorRequest)
        );
        monitor.setCurrentConfig(config);
        monitor.setEnabled(false);
        monitor = monitorRepository.save(monitor);
        monitorRepository.flush(); // Synchronizes pending entity changes in app with the database
        MonitorResponse response = buildMonitorResponse(monitor, config);
        log.info("Monitor creation processed: monitorId={}, userId={}", monitor.getId(), user.getId());
        return response;
    }

    @Transactional
    public MonitorResponse updateMonitorConfig(Long monitorId, UpdateMonitorRequest updateMonitorRequest) {
        Monitor monitor = monitorRepository // Pessimistic Locking
                .findForUpdateByUser_IdAndId(currentUserProvider.getCurrentUserId(), monitorId).get();
        MonitorConfig oldConfig = monitor.getCurrentConfig();

        MonitorConfig newConfig = this.updateNewMonitorConfig(monitor, oldConfig, updateMonitorRequest);
        if (hasSameSettings(oldConfig, newConfig)) {
            MonitorResponse response = buildMonitorResponse(monitor, oldConfig);
            log.info("New config has same settings for monitorId={} , monitorConfigId {}", monitor.getId(), oldConfig.getId());
            return response;
        }
        if (newConfig.getTimeoutInMillis() >= newConfig.getCheckIntervalInMillis()) {
            throw new InvalidInputException("timeoutInMillis should be less than (checkIntervalInSeconds * 1000)");
        }

        oldConfig.setEndedAt(Instant.now()); // Current config ended
        monitorConfigRepository.save(oldConfig);

        newConfig = monitorConfigRepository.save(newConfig); // New config stored in db

        monitor.setCurrentConfig(newConfig);

        if (!oldConfig.getUrl().equals(newConfig.getUrl()) ||
                !oldConfig.getExpectedStatusCode().equals(newConfig.getExpectedStatusCode())
        ) {
            monitor.setStatus(MonitorStatus.NEW);
            monitor.setConsecutiveFailures(0);
            monitor.setNextCheckAt(monitor.isEnabled() ? Instant.now() : null);
            log.info("Setting monitor status to NEW for monitorId: {}", monitor.getId());
        }
        monitorRepository.save(monitor); // Monitor updated with new config

        monitorRepository.flush(); // Synchronizes pending entity changes in app with the database
        MonitorResponse response = buildMonitorResponse(monitor, newConfig);
        log.info("Monitor update processed: monitorId={} , monitorConfigId {}", monitor.getId(), newConfig.getId());
        return response;
    }

    @Transactional(readOnly = true)
    public MonitorResponse getMonitorById(Long monitorId) {
        Monitor monitor = monitorRepository.findByUser_IdAndId(currentUserProvider.getCurrentUserId(), monitorId).get();
        MonitorConfig config = monitor.getCurrentConfig();
        MonitorResponse response = buildMonitorResponse(monitor, config);
        log.info("{} Monitors found for user", response);
        return response;
    }

    @Transactional(readOnly = true)
    public List<MonitorResponse> getMyMonitors() {
        List<MonitorResponse> myMonitors =
                monitorRepository.findByUser_Id(currentUserProvider.getCurrentUserId())
                        .stream()
                        .map(monitor -> buildMonitorResponse(monitor, monitor.getCurrentConfig())
                        ).toList();
        log.info("{} Monitors found for user", myMonitors.size());
        return myMonitors;
    }

    @Transactional
    public APIResponse enableDisableMonitor(Long monitorId, EnableDisableMonitorRequest enableDisableMonitorRequest) {
        APIResponse apiResponse;
        final Long userId = currentUserProvider.getCurrentUserId();
        final Instant now = Instant.now();
        final Boolean enabled = enableDisableMonitorRequest.enabled();
        if (monitorRepository.enableDisableMonitor(
                monitorId,
                userId,
                enabled,
                now,
                enabled ? now : null) > 0) {
            apiResponse = new APIResponse("Success",
                    "monitorId: " + monitorId +
                            " enable state changed to "
                            + enabled);
            log.info(String.valueOf(apiResponse));
            return apiResponse;
        }
        if (monitorRepository.existsByUser_IdAndId(userId, monitorId)) {
            apiResponse = new APIResponse("Success",
                    "monitorId: " + monitorId +
                            " enable state is already "
                            + enabled);
            log.info(String.valueOf(apiResponse));
            return apiResponse;
        } else {
            throw new NoSuchElementException();
        }
    }

    private MonitorResponse buildMonitorResponse(Monitor monitor, MonitorConfig config) {
        return new MonitorResponse(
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
                Math.divideExact(config.getCheckIntervalInMillis(), 1000L),
                config.getFailureThreshold(),
                config.getReminderAfterFailures()
        );
    }

    private MonitorConfig createNewMonitorConfig(Monitor monitor, CreateMonitorRequest createMonitorRequest) {
        return new MonitorConfig(monitor,
                1,
                createMonitorRequest.name().trim(),
                createMonitorRequest.url().trim(),
                createMonitorRequest.expectedStatusCode(),
                createMonitorRequest.timeoutInMillis(),
                Math.multiplyExact(createMonitorRequest.checkIntervalInSeconds(), 1000L),
                createMonitorRequest.failureThreshold(),
                createMonitorRequest.reminderAfterFailures()
        );
    }

    private MonitorConfig updateNewMonitorConfig(Monitor monitor, MonitorConfig currentConfig, UpdateMonitorRequest updateMonitorRequest) {
        String name = updateMonitorRequest.name() != null
                ? updateMonitorRequest.name() : currentConfig.getName();
        String url = updateMonitorRequest.url() != null
                ? updateMonitorRequest.url() : currentConfig.getUrl();
        Integer expectedStatusCode = updateMonitorRequest.expectedStatusCode() != null
                ? updateMonitorRequest.expectedStatusCode() : currentConfig.getExpectedStatusCode();
        Long timeoutInMillis = updateMonitorRequest.timeoutInMillis() != null
                ? updateMonitorRequest.timeoutInMillis() : currentConfig.getTimeoutInMillis();
        Long checkIntervalInMilliSeconds = updateMonitorRequest.checkIntervalInSeconds() != null
                ? updateMonitorRequest.checkIntervalInSeconds() : currentConfig.getCheckIntervalInMillis();
        if (updateMonitorRequest.checkIntervalInSeconds() != null) {
            checkIntervalInMilliSeconds = Math.multiplyExact(checkIntervalInMilliSeconds, 1000L);
        }
        Integer failureThreshold = updateMonitorRequest.failureThreshold() != null
                ? updateMonitorRequest.failureThreshold() : currentConfig.getFailureThreshold();
        Integer reminderAfterFailures = updateMonitorRequest.reminderAfterFailures() != null
                ? updateMonitorRequest.reminderAfterFailures() : currentConfig.getReminderAfterFailures();

        return new MonitorConfig(
                monitor,
                Math.addExact(currentConfig.getVersion(), 1),
                name.trim(),
                url.trim(),
                expectedStatusCode,
                timeoutInMillis,
                checkIntervalInMilliSeconds,
                failureThreshold,
                reminderAfterFailures
        );
    }

    private boolean hasSameSettings(MonitorConfig oldConfig, MonitorConfig newConfig) {
        return oldConfig.getName().equals(newConfig.getName())
                && oldConfig.getUrl().equals(newConfig.getUrl())
                && oldConfig.getExpectedStatusCode().equals(newConfig.getExpectedStatusCode())
                && oldConfig.getTimeoutInMillis().equals(newConfig.getTimeoutInMillis())
                && oldConfig.getCheckIntervalInMillis().equals(newConfig.getCheckIntervalInMillis())
                && oldConfig.getFailureThreshold().equals(newConfig.getFailureThreshold())
                && oldConfig.getReminderAfterFailures().equals(newConfig.getReminderAfterFailures());
    }
}