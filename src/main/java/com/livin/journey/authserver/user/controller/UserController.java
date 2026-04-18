package com.livin.journey.authserver.user.controller;

import com.livin.journey.authserver.user.dto.PageResponse;
import com.livin.journey.authserver.user.dto.PasswordResetRequest;
import com.livin.journey.authserver.user.dto.PasswordResetResponse;
import com.livin.journey.authserver.user.dto.UserResponse;
import com.livin.journey.authserver.user.dto.UserStatusUpdateRequest;
import com.livin.journey.authserver.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/members")
    public PageResponse<UserResponse> listMembers(Pageable pageable) {
        return userService.getMembers(pageable);
    }

    @GetMapping("/admins")
    public PageResponse<UserResponse> listAdmins(Pageable pageable) {
        return userService.getAdmins(pageable);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }

    @PatchMapping("/{id}/status")
    public UserResponse updateStatus(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateRequest request) {
        return userService.updateUserStatus(id, request);
    }

    @PostMapping("/{id}/reset-password")
    @ResponseStatus(HttpStatus.OK)
    public PasswordResetResponse resetPassword(@PathVariable Long id,
            @Valid @RequestBody PasswordResetRequest request) {
        return userService.resetPassword(id, request);
    }
}