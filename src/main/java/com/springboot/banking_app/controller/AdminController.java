package com.springboot.banking_app.controller;

import com.springboot.banking_app.dto.ResilienceStatusDto;
import com.springboot.banking_app.service.external.ResilienceConfigService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/resilience")
public class AdminController {

    private final ResilienceConfigService resilienceConfigService;

    public AdminController(ResilienceConfigService resilienceConfigService) {
        this.resilienceConfigService = resilienceConfigService;
    }

    @GetMapping("/status")
    public ResponseEntity<ResilienceStatusDto> getStatus() {
        return ResponseEntity.ok(new ResilienceStatusDto(resilienceConfigService.isSimulateFailureEnabled()));
    }

    @PutMapping("/simulate-failure")
    public ResponseEntity<ResilienceStatusDto> setSimulateFailure(@RequestBody Map<String, Boolean> body) {
        boolean enabled = Boolean.TRUE.equals(body.get("enabled"));
        resilienceConfigService.setSimulateFailure(enabled);
        return ResponseEntity.ok(new ResilienceStatusDto(enabled));
    }
}
