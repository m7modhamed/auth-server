package com.livin.journey.authserver.security.handler;

import com.livin.journey.authserver.common.excption.AccountDeactivatedException;
import com.livin.journey.authserver.common.excption.AccountSuspendedException;
import com.livin.journey.authserver.user.service.UserService;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final UserService userService;

    @PostConstruct
    void init() {
        setDefaultFailureUrl("/login?error");
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        String username = request.getParameter("username");
        if (username != null && !username.isBlank()) {
            userService.registerFailedLogin(username);
        }

        Throwable rootCause = findRootCause(exception);
        if (rootCause instanceof AccountSuspendedException) {
            setDefaultFailureUrl("/login?error=account_suspended");
        } else if (rootCause instanceof AccountDeactivatedException) {
            setDefaultFailureUrl("/login?error=account_deactivated");
        } else {
            setDefaultFailureUrl("/login?error");
        }

        super.onAuthenticationFailure(request, response, exception);
    }

    private Throwable findRootCause(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        return current;
    }
}