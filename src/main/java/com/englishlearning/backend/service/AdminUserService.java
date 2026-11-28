package com.englishlearning.backend.service;

import com.englishlearning.backend.dto.AdminUserResponse;
import com.englishlearning.backend.dto.AdminUserStatusRequest;
import com.englishlearning.backend.entity.User;
import com.englishlearning.backend.repository.UserRepository;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepository userRepository;

    public AdminUserService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    // Lay danh sach tai khoan
    @Transactional(readOnly = true)
    public List<AdminUserResponse> getAllUsers(
            String adminUsername
    ) {

        validateAdmin(adminUsername);

        return userRepository
                .findAll(
                        Sort.by(Sort.Direction.DESC, "id")
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Lay thong tin chi tiet tai khoan
    @Transactional(readOnly = true)
    public AdminUserResponse getUserById(
            Long userId,
            String adminUsername
    ) {

        validateAdmin(adminUsername);

        User user = findUser(userId);

        return toResponse(user);
    }

    // Khoa hoac mo khoa tai khoan
    @Transactional
    public AdminUserResponse updateUserStatus(
            Long userId,
            String adminUsername,
            AdminUserStatusRequest request
    ) {

        validateAdmin(adminUsername);

        User user = findUser(userId);

        // Khong cho phep thay doi trang thai ADMIN
        if (!"USER".equals(user.getRole().getName())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Cannot change administrator status"
            );
        }

        user.setStatus(request.status());

        User savedUser =
                userRepository.saveAndFlush(user);

        return toResponse(savedUser);
    }

    // Tim tai khoan theo ID
    private User findUser(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    // Kiem tra quyen ADMIN trong database
    private void validateAdmin(String username) {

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

    // Chuyen Entity sang DTO
    private AdminUserResponse toResponse(User user) {

        return new AdminUserResponse(

                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getAvatarUrl(),
                user.getRole().getName(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}