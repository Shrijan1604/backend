package com.springboot.banking_app.service.impl;

import com.springboot.banking_app.dto.*;
import com.springboot.banking_app.entity.Account;
import com.springboot.banking_app.entity.Transaction;
import com.springboot.banking_app.entity.TransactionLedger;
import com.springboot.banking_app.entity.User;
import com.springboot.banking_app.exception.AccountException;
import com.springboot.banking_app.exception.AuthException;
import com.springboot.banking_app.mapper.AccountMapper;
import com.springboot.banking_app.repository.AccountRepository;
import com.springboot.banking_app.repository.TransactionLedgerRepository;
import com.springboot.banking_app.repository.TransactionRepository;
import com.springboot.banking_app.repository.UserRepository;
import com.springboot.banking_app.security.JwtTokenProvider;
import com.springboot.banking_app.security.TotpService;
import com.springboot.banking_app.service.AuthService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TotpService totpService;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider jwtTokenProvider,
                           TotpService totpService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.totpService = totpService;
    }

    @Override
    public JwtAuthResponse register(RegisterDto registerDto) {
        if (userRepository.existsByEmail(registerDto.email())) {
            throw new AuthException("Email is already registered: " + registerDto.email());
        }

        User user = new User();
        user.setName(registerDto.name());
        user.setEmail(registerDto.email());
        user.setPassword(passwordEncoder.encode(registerDto.password()));
        user.setRole("ROLE_USER");
        user.setCreatedAt(LocalDateTime.now());
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(registerDto.email());
        return new JwtAuthResponse(token, "Bearer");
    }

    @Override
    public JwtAuthResponse login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginDto.email(), loginDto.password())
        );

        User user = userRepository.findByEmail(loginDto.email())
                .orElseThrow(() -> new AuthException("User not found"));

        if (user.isMfaEnabled()) {
            String mfaToken = jwtTokenProvider.generateMfaPendingToken(user.getEmail());
            return new JwtAuthResponse(null, "Bearer", true, mfaToken);
        }

        String token = jwtTokenProvider.generateToken(authentication);
        return new JwtAuthResponse(token, "Bearer");
    }

    @Override
    public JwtAuthResponse completeMfaLogin(MfaLoginDto mfaLoginDto) {
        if (!jwtTokenProvider.validateToken(mfaLoginDto.mfaToken())
                || !jwtTokenProvider.isMfaPendingToken(mfaLoginDto.mfaToken())) {
            throw new AuthException("Invalid or expired MFA session");
        }

        String email = jwtTokenProvider.getUsernameFromToken(mfaLoginDto.mfaToken());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthException("User not found"));

        if (!totpService.verifyCode(user.getTotpSecret(), mfaLoginDto.code())) {
            throw new AuthException("Invalid TOTP code");
        }

        String token = jwtTokenProvider.generateToken(email);
        return new JwtAuthResponse(token, "Bearer");
    }

    @Override
    public MfaSetupResponse setupMfa() {
        User user = getCurrentUser();
        String secret = totpService.generateSecret();
        user.setTotpSecret(secret);
        user.setMfaEnabled(false);
        userRepository.save(user);
        return new MfaSetupResponse(secret, totpService.buildOtpAuthUrl(user.getEmail(), secret));
    }

    @Override
    public void verifyAndEnableMfa(MfaVerifyDto mfaVerifyDto) {
        User user = getCurrentUser();
        if (!totpService.verifyCode(user.getTotpSecret(), mfaVerifyDto.code())) {
            throw new AuthException("Invalid TOTP code");
        }
        user.setMfaEnabled(true);
        userRepository.save(user);
    }

    @Override
    public void disableMfa(MfaVerifyDto mfaVerifyDto) {
        User user = getCurrentUser();
        if (!totpService.verifyCode(user.getTotpSecret(), mfaVerifyDto.code())) {
            throw new AuthException("Invalid TOTP code");
        }
        user.setMfaEnabled(false);
        user.setTotpSecret(null);
        userRepository.save(user);
    }

    private User getCurrentUser() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AuthException("Authentication required");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new AuthException("User not found"));
    }
}
