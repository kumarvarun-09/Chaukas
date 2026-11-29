package com.chaukas.monitor;

import com.chaukas.auth.CurrentUserProvider;
import com.chaukas.monitor.dto.CreateMonitorRequest;
import com.chaukas.monitor.dto.MonitorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/monitor")
@RequiredArgsConstructor
public class MonitorController {
    private final CurrentUserProvider currentUserProvider;
    private final MonitorService monitorService;

    @GetMapping("/hello")
    public String monitor() {
        return String.valueOf(currentUserProvider.getCurrentUserId());
    }

    public ResponseEntity<MonitorResponse> createMonitor(@RequestBody CreateMonitorRequest createMonitorRequest) {

    }
}
