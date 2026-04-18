package com.livin.journey.authserver.user.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserResponse {
    Long id;
    String username;
    String email;
    String role;
    boolean active;
    boolean suspend;
    Integer failedAttempts;
}