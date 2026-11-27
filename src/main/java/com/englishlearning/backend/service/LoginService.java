package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.LoginRequest;
import com.englishlearning.backend.dto.LoginResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.nio.charset.StandardCharsets;

@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.expiration}")
    private Long expiration;

    public LoginService(
            AuthenticationManager authenticationManager,
            JwtEncoder jwtEncoder
    ) {
        this.authenticationManager = authenticationManager;
        this.jwtEncoder = jwtEncoder;
    }

    public LoginResponse login(LoginRequest request) {

        // Kiem tra gioi han mat khau BCrypt
        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password exceeds 72 bytes"
            );
        }

        Authentication authentication;

        // Xac thuc tai khoan
        try {

            authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.username().trim(),
                                    request.password()
                            )
                    );

        } catch (BadCredentialsException |
                 AccountStatusException ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        Instant now = Instant.now();

        // Lay danh sach quyen
        List<String> roles =
                authentication.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .map(role ->
                                role.replaceFirst("^ROLE_", "")
                        )
                        .toList();

        // Xay dung noi dung JWT
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("english-learning-backend")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        // Ky va tao JWT
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();

        return new LoginResponse(
                token,
                "Bearer",
                expiration,
                authentication.getName(),
                roles.get(0)
        );
    }
}