package com.chaukas.monitor;

import com.chaukas.auth.CurrentUserProvider;
import com.chaukas.dto.APIResponse;
import com.chaukas.monitor.dto.CreateMonitorRequest;
import com.chaukas.monitor.dto.EnableDisableMonitorRequest;
import com.chaukas.monitor.dto.MonitorResponse;
import com.chaukas.monitor.dto.UpdateMonitorRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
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

    @PatchMapping("/{id}/config")
    public ResponseEntity<MonitorResponse> updateMonitorConfig(@PathVariable("id") Long monitorId , @Valid @RequestBody UpdateMonitorRequest updateMonitorRequest){
        MonitorResponse response = monitorService.updateMonitorConfig(monitorId, updateMonitorRequest);
        return ResponseEntity.status(HttpStatus.OK).body(response);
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

    @PatchMapping("/{id}")
    public ResponseEntity<APIResponse> enableDisableMonitor(@PathVariable("id") Long monitorId, @Valid @RequestBody EnableDisableMonitorRequest enableDisableMonitorRequest) {
        APIResponse apiResponse = monitorService.enableDisableMonitor(monitorId, enableDisableMonitorRequest);
        log.info(String.valueOf(apiResponse));
        return ResponseEntity.ok().body(apiResponse);
    }
}
