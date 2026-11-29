package com.chaukas.monitor;

import com.chaukas.auth.CurrentUserProvider;
import com.chaukas.monitor.dto.CreateMonitorRequest;
import com.chaukas.monitor.dto.MonitorResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/monitors")
@RequiredArgsConstructor
public class MonitorController {
    private final CurrentUserProvider currentUserProvider;
    private final MonitorService monitorService;

    @GetMapping("/hello")
    public String monitor() {
        return String.valueOf("Hello user " + currentUserProvider.getCurrentUserId());
    }

    @PostMapping()
    public ResponseEntity<MonitorResponse> createMonitor(@Valid @RequestBody CreateMonitorRequest createMonitorRequest) {
        MonitorResponse response = monitorService.createMonitor(createMonitorRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<MonitorResponse>> getMyMonitors() {
        List<MonitorResponse> monitors = monitorService.getMyMonitors();
        return ResponseEntity.ok().body(monitors);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MonitorResponse> getMonitor(@PathVariable("id") Long monitorId) {
        MonitorResponse monitor = monitorService.getMonitorById(monitorId);
        return ResponseEntity.ok().body(monitor);
    }
}
