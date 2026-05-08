package com.tasktracker.controller;

import com.tasktracker.config.AppProperties;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/info")
@RequiredArgsConstructor
@Tag(name = "Info", description = "Application info endpoint")
public class InfoController {

    private final AppProperties appProperties;

    @GetMapping
    @Operation(summary = "Get application info")
    public ResponseEntity<Map<String, String>> getInfo() {
        return ResponseEntity.ok(Map.of(
                "name", appProperties.getName(),
                "version", appProperties.getVersion()
        ));
    }
}
