package com.chaukas.healthcheck.dto;

import java.time.Instant;

public record HealthCheckTask(
        Long monitorId,
        Long monitorConfigId,
        String url,
        Integer expectedStatusCode,
        Long timeoutInMillis
        ,
        Instant scheduledAt
) {
}
