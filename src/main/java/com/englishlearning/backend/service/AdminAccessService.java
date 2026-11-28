package com.englishlearning.backend.service;

import com.englishlearning.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminAccessService {

    private final UserRepository userRepository;

    public AdminAccessService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public void validateAdmin(String username) {

        userRepository.findByUsername(username)
                .filter(user ->
                        Boolean.TRUE.equals(user.getStatus())
                                && "ADMIN".equals(
                                user.getRole().getName()
                        ))
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.FORBIDDEN,
                                "Administrator access required"
                        )
                );
    }
}