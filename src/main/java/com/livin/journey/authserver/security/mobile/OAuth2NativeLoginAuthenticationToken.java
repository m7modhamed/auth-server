package com.livin.journey.authserver.security.mobile;

import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import java.util.Collections;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

@Getter
public class OAuth2NativeLoginAuthenticationToken extends AbstractAuthenticationToken {

    // Define the custom grant type constant here
    public static final AuthorizationGrantType NATIVE_LOGIN_GRANT =
            new AuthorizationGrantType("native-login");

    private final String clientId;
    private final String username;
    private final String password;
    private final String codeVerifier;

    public OAuth2NativeLoginAuthenticationToken(String clientId, String username, String password, String codeVerifier) {
        super(Collections.emptyList());
        this.clientId = clientId;
        this.username = username;
        this.password = password;
        this.codeVerifier = codeVerifier;
        setAuthenticated(false);
    }

    // Add this getter to resolve the compilation error
    public AuthorizationGrantType getGrantType() {
        return NATIVE_LOGIN_GRANT;
    }

    @Override public Object getCredentials() { return this.password; }
    @Override public Object getPrincipal() { return this.username; }
}
