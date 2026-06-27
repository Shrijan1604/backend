package com.springboot.banking_app.controller;

import com.springboot.banking_app.dto.*;
import com.springboot.banking_app.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<JwtAuthResponse> register(@RequestBody RegisterDto registerDto) {
        return new ResponseEntity<>(authService.register(registerDto), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthResponse> login(@RequestBody LoginDto loginDto) {
        return ResponseEntity.ok(authService.login(loginDto));
    }

    @PostMapping("/mfa/login")
    public ResponseEntity<JwtAuthResponse> completeMfaLogin(@RequestBody MfaLoginDto mfaLoginDto) {
        return ResponseEntity.ok(authService.completeMfaLogin(mfaLoginDto));
    }

    @PostMapping("/mfa/setup")
    public ResponseEntity<MfaSetupResponse> setupMfa() {
        return ResponseEntity.ok(authService.setupMfa());
    }

    @PostMapping("/mfa/verify")
    public ResponseEntity<Map<String, String>> verifyMfa(@RequestBody MfaVerifyDto mfaVerifyDto) {
        authService.verifyAndEnableMfa(mfaVerifyDto);
        return ResponseEntity.ok(Map.of("message", "MFA enabled successfully"));
    }

    @PostMapping("/mfa/disable")
    public ResponseEntity<Map<String, String>> disableMfa(@RequestBody MfaVerifyDto mfaVerifyDto) {
        authService.disableMfa(mfaVerifyDto);
        return ResponseEntity.ok(Map.of("message", "MFA disabled successfully"));
    }
}
