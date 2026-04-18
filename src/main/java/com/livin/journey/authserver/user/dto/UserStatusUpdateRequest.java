package com.livin.journey.authserver.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserStatusUpdateRequest {

    @NotNull(message = "Active status must not be null")
    Boolean active;

    @NotNull(message = "Suspend status must not be null")
    Boolean suspend;
}