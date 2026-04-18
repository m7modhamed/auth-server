package com.livin.journey.authserver.common.error;

import lombok.Builder;
import lombok.Value;

import java.time.Instant;
import java.util.List;

@Value
@Builder
public class ApiErrorResponse {
    Instant timestamp;
    int status;
    String error;
    String message;
    String path;
    List<FieldErrorResponse> fieldErrors;

    @Value
    @Builder
    public static class FieldErrorResponse {
        String field;
        String message;
    }
}