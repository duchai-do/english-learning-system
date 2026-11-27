package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.UserProfileResponse;
import com.englishlearning.backend.entity.User;
import com.englishlearning.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(
            String username
    ) {

        User user = userRepository
                .findByUsername(username)
                .filter(item ->
                        Boolean.TRUE.equals(item.getStatus()))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );

        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                List.of(user.getRole().getName()),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}