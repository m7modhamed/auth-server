package com.livin.journey.authserver.user.controller;

import com.livin.journey.authserver.user.dto.DashboardStatsResponse;
import com.livin.journey.authserver.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;

    @GetMapping("/stats")
    public DashboardStatsResponse stats() {
        return userService.getDashboardStats();
    }
}