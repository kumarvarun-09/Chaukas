package com.chaukas.monitor.dto;

import jakarta.validation.constraints.NotNull;

public record EnableDisableMonitorRequest(
        @NotNull
        Boolean enabled
) {
}
