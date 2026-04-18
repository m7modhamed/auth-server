package com.livin.journey.authserver.user.service.impl;

import com.livin.journey.authserver.user.domain.AppUser;
import com.livin.journey.authserver.user.domain.Role;
import com.livin.journey.authserver.common.excption.ApiBadRequestException;
import com.livin.journey.authserver.common.excption.ApiNotFoundException;
import com.livin.journey.authserver.user.dto.DashboardStatsResponse;
import com.livin.journey.authserver.user.dto.PageResponse;
import com.livin.journey.authserver.user.dto.PasswordResetRequest;
import com.livin.journey.authserver.user.dto.PasswordResetResponse;
import com.livin.journey.authserver.user.dto.UserResponse;
import com.livin.journey.authserver.user.dto.UserStatusUpdateRequest;
import com.livin.journey.authserver.user.mapper.UserMapper;
import com.livin.journey.authserver.user.repository.UserRepository;
import com.livin.journey.authserver.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final List<Role> MEMBER_ROLES = List.of(Role.MEMBER);
    private static final List<Role> ADMIN_ROLES = List.of(Role.ADMIN_VIEW_ONLY, Role.SUPER_ADMIN);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getMembers(Pageable pageable) {
        return toPageResponse(userRepository.findByRoleIn(MEMBER_ROLES, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAdmins(Pageable pageable) {
        return toPageResponse(userRepository.findByRoleIn(ADMIN_ROLES, pageable));
    }

    private PageResponse<UserResponse> toPageResponse(Page<AppUser> page) {
        return PageResponse.<UserResponse>builder().content(userMapper.toResponseList(page.getContent()))
                .page(page.getNumber()).size(page.getSize()).totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages()).build();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserById(id));
    }

    @Override
    public UserResponse updateUserStatus(Long id, UserStatusUpdateRequest request) {
        AppUser user = findUserById(id);
        boolean active = Boolean.TRUE.equals(request.getActive());
        boolean suspend = Boolean.TRUE.equals(request.getSuspend());

        if (active && suspend) {
            throw new ApiBadRequestException("User cannot be active and suspended at the same time");
        }

        user.setActive(active);
        user.setSuspend(suspend);
        if (active) {
            user.setFailedAttempts(0);
        }
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public PasswordResetResponse resetPassword(Long id, PasswordResetRequest request) {
        AppUser user = findUserById(id);
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setFailedAttempts(0);
        userRepository.save(user);
        return PasswordResetResponse.builder().message("Password reset successfully.").build();
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardStatsResponse getDashboardStats() {
        long roleCount = Arrays.stream(Role.values()).count();

        return DashboardStatsResponse.builder().memberCount(userRepository.countByRoleIn(MEMBER_ROLES))
                .adminCount(userRepository.countByRoleIn(ADMIN_ROLES)).roleCount(roleCount).build();
    }

    @Override
    public void registerFailedLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            int failedAttempts = Objects.requireNonNullElse(user.getFailedAttempts(), 0) + 1;
            user.setFailedAttempts(failedAttempts);
            if (failedAttempts >= 3) {
                user.setActive(false);
                user.setSuspend(true);
            }
            userRepository.save(user);
        });
    }

    @Override
    public void registerSuccessfulLogin(String username) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setFailedAttempts(0);
            userRepository.save(user);
        });
    }

    private AppUser findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ApiNotFoundException("User not found"));
    }

}