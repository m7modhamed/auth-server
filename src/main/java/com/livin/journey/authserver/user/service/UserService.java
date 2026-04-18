package com.livin.journey.authserver.user.service;

import com.livin.journey.authserver.user.dto.DashboardStatsResponse;
import com.livin.journey.authserver.user.dto.PageResponse;
import com.livin.journey.authserver.user.dto.PasswordResetRequest;
import com.livin.journey.authserver.user.dto.PasswordResetResponse;
import com.livin.journey.authserver.user.dto.UserResponse;
import com.livin.journey.authserver.user.dto.UserStatusUpdateRequest;
import org.springframework.data.domain.Pageable;

public interface UserService {

    PageResponse<UserResponse> getMembers(Pageable pageable);

    PageResponse<UserResponse> getAdmins(Pageable pageable);

    UserResponse getUserById(Long id);

    UserResponse updateUserStatus(Long id, UserStatusUpdateRequest request);

    PasswordResetResponse resetPassword(Long id, PasswordResetRequest request);

    DashboardStatsResponse getDashboardStats();

    void registerFailedLogin(String username);

    void registerSuccessfulLogin(String username);
}