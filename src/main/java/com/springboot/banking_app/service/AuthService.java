package com.springboot.banking_app.service;

import com.springboot.banking_app.dto.*;

public interface AuthService {
    JwtAuthResponse register(RegisterDto registerDto);

    JwtAuthResponse login(LoginDto loginDto);

    JwtAuthResponse completeMfaLogin(MfaLoginDto mfaLoginDto);

    MfaSetupResponse setupMfa();

    void verifyAndEnableMfa(MfaVerifyDto mfaVerifyDto);

    void disableMfa(MfaVerifyDto mfaVerifyDto);
}
