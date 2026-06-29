package com.dubin.sample.demo.web;

import com.dubin.sample.application.lock.DistributedLockService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

/**
 * REST example for distributed locking with timeout handling.
 */
@RestController
@RequestMapping("/api/v1/demo/locks")
@Tag(name = "Locks", description = "Distributed lock acquire/release")
public class LockDemoController {

    private final DistributedLockService lockService;

    public LockDemoController(DistributedLockService lockService) {
        this.lockService = lockService;
    }

    @PostMapping("/{resource}/process")
    @Operation(summary = "Process resource under distributed lock")
    public ResponseEntity<Map<String, Object>> process(@PathVariable String resource) {
        String result = lockService.executeWithLock(
                "resource:" + resource,
                Duration.ofSeconds(3),
                Duration.ofSeconds(30),
                () -> "processed-" + resource + "-" + System.currentTimeMillis());
        return ResponseEntity.ok(Map.of("resource", resource, "result", result));
    }
}
