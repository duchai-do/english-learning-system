package com.englishlearning.backend.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminTestController {

    @GetMapping("/test")
    public Map<String, Object> testAdmin(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return Map.of(
                "message", "Admin access successful",
                "username", jwt.getSubject(),
                "roles", jwt.getClaimAsStringList("roles")
        );
    }
}