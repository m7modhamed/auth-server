package com.livin.journey.authserver.security.mobile;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationConverter;

public class OAuth2NativeLoginAuthenticationConverter implements AuthenticationConverter {
    @Override
    public Authentication convert(HttpServletRequest request) {
        String grantType = request.getParameter("grant_type");
        if (!"native-login".equals(grantType)) {
            return null;
        }

        String clientId = request.getParameter("client_id");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String codeVerifier = request.getParameter("code_verifier");

        return new OAuth2NativeLoginAuthenticationToken(clientId, username, password, codeVerifier);
    }
}