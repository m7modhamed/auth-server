package com.livin.journey.authserver.user.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DashboardStatsResponse {
    long roleCount;
    long adminCount;
    long memberCount;
}