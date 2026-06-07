package com.example.ss20_bai1.service;

import com.example.ss20_bai1.dto.AuthResponse;
import com.example.ss20_bai1.dto.LoginRequest;
import com.example.ss20_bai1.dto.RefreshTokenRequest;
import com.example.ss20_bai1.entity.Employee;
import com.example.ss20_bai1.entity.Token;
import com.example.ss20_bai1.entity.TokenType;
import com.example.ss20_bai1.repository.EmployeeRepository;
import com.example.ss20_bai1.repository.TokenRepository;
import com.example.ss20_bai1.service.jwt.JwtService;
import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final TokenRepository tokenRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        Employee employee = employeeRepository.findByUsername(request.getUsername()).orElseThrow();

        String accessToken = jwtService.generateAccessToken(employee);

        String refreshToken = jwtService.generateRefreshToken(employee);

        saveToken(
                employee,
                accessToken,
                TokenType.ACCESS
        );

        saveToken(
                employee,
                refreshToken,
                TokenType.REFRESH
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    private void saveToken(
            Employee employee,
            String tokenValue,
            TokenType tokenType
    ) {

        Token token = Token.builder()
                .tokenValue(tokenValue)
                .tokenType(tokenType)
                .expired(false)
                .revoked(false)
                .employee(employee)
                .build();

        tokenRepository.save(token);
    }

    public AuthResponse refreshToken(RefreshTokenRequest request) {

        Token refreshToken =
                tokenRepository.findByTokenValue(request.getRefreshToken())
                        .orElseThrow(() -> new RuntimeException("Không thấy refresh token"));

        if (refreshToken.getRevoked() || refreshToken.getExpired()) {
            throw new RuntimeException("Refresh token không hợp lệ");
        }

        Employee employee = refreshToken.getEmployee();

        String newAccessToken = jwtService.generateAccessToken(employee);

        saveToken(employee, newAccessToken, TokenType.ACCESS);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .build();
    }

    public void logout(String username) {

        Employee employee =
                employeeRepository.findByUsername(username)
                        .orElseThrow(() -> new RuntimeException("Không thấy người dùng"));

        var validTokens = tokenRepository.findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(employee.getId());

        validTokens.stream()
                .forEach(token -> {
                    token.setExpired(true);
                    token.setRevoked(true);
                });

        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();
    }
}