package com.livin.journey.authserver.security.mobile;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.security.Principal;

@RequiredArgsConstructor
public class OAuth2NativeLoginAuthenticationProvider implements AuthenticationProvider {
    private final OAuth2AuthorizationService authorizationService;
    private final OAuth2TokenGenerator<?> tokenGenerator;
    private final RegisteredClientRepository registeredClientRepository;
    private final AuthenticationManager authenticationManager; // For verifying user credentials

    // Constructor injection here...

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        OAuth2NativeLoginAuthenticationToken nativeToken = (OAuth2NativeLoginAuthenticationToken) authentication;

        // 1. Validate the registered client
        RegisteredClient registeredClient = this.registeredClientRepository.findByClientId(nativeToken.getClientId());
        if (registeredClient == null) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
        }

        // Ensure the client registration allows refresh tokens
        if (!registeredClient.getAuthorizationGrantTypes().contains(AuthorizationGrantType.REFRESH_TOKEN)) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.UNAUTHORIZED_CLIENT);
        }

        // 2. Validate user credentials natively
        Authentication userAuth = this.authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(nativeToken.getUsername(), nativeToken.getPassword())
        );

        // 3. Base context for token generation
        DefaultOAuth2TokenContext.Builder tokenContextBuilder = DefaultOAuth2TokenContext.builder()
                .registeredClient(registeredClient)
                .principal(userAuth)
                .authorizationServerContext(AuthorizationServerContextHolder.getContext())
                .authorizationGrantType(nativeToken.getGrantType())
                .authorizedScopes(registeredClient.getScopes());

        // 4. Generate Access Token
        OAuth2TokenContext accessTokenContext = tokenContextBuilder.tokenType(OAuth2TokenType.ACCESS_TOKEN).build();
        OAuth2Token generatedAccessToken = this.tokenGenerator.generate(accessTokenContext);
        if (generatedAccessToken == null) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.SERVER_ERROR);
        }

        OAuth2AccessToken accessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                generatedAccessToken.getTokenValue(),
                generatedAccessToken.getIssuedAt(),
                generatedAccessToken.getExpiresAt(),
                accessTokenContext.getAuthorizedScopes()
        );

        // 5. Generate Refresh Token
        OAuth2TokenContext refreshTokenContext = tokenContextBuilder.tokenType(OAuth2TokenType.REFRESH_TOKEN).build();
        OAuth2Token generatedRefreshToken = this.tokenGenerator.generate(refreshTokenContext);

        OAuth2RefreshToken refreshToken = null;
        if (generatedRefreshToken != null) {
            refreshToken = new OAuth2RefreshToken(
                    generatedRefreshToken.getTokenValue(),
                    generatedRefreshToken.getIssuedAt(),
                    generatedRefreshToken.getExpiresAt()
            );
        }

        // 6. Build and save authorization state containing BOTH tokens
        OAuth2Authorization.Builder authorizationBuilder = OAuth2Authorization.withRegisteredClient(registeredClient)
                .principalName(userAuth.getName())
                .authorizationGrantType(nativeToken.getGrantType())
                .attribute(Principal.class.getName(), userAuth)
                .token(accessToken);

        if (refreshToken != null) {
            authorizationBuilder.refreshToken(refreshToken);
        }

        OAuth2Authorization authorization = authorizationBuilder.build();
        this.authorizationService.save(authorization);

        // 7. Return the token composite response containing the refresh token
        return new OAuth2AccessTokenAuthenticationToken(registeredClient, userAuth, accessToken, refreshToken);
    }

//    @Override
//    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
//        OAuth2NativeLoginAuthenticationToken nativeToken = (OAuth2NativeLoginAuthenticationToken) authentication;
//
//        // 1. Validate the registered client
//        RegisteredClient registeredClient = this.registeredClientRepository.findByClientId(nativeToken.getClientId());
//        if (registeredClient == null) {
//            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
//        }
//
//        // 2. Validate user credentials natively
//        Authentication userAuth = authenticationManager.authenticate(
//                new UsernamePasswordAuthenticationToken(nativeToken.getUsername(), nativeToken.getPassword())
//        );
//
//        // Optional: Implement your own custom verification matching code_verifier against a pre-sent challenge if tracking state.
//
//        // 3. Generate Access Token
//        OAuth2TokenContext tokenContext = DefaultOAuth2TokenContext.builder()
//                .registeredClient(registeredClient)
//                .principal(userAuth)
//                .authorizationServerContext(AuthorizationServerContextHolder.getContext())
//                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
//                .authorizationGrantType(nativeToken.getGrantType())
//                .build();
//
//        OAuth2Token generatedAccessToken = this.tokenGenerator.generate(tokenContext);
//        OAuth2AccessToken accessToken = new OAuth2AccessToken(
//                OAuth2AccessToken.TokenType.BEARER,
//                generatedAccessToken.getTokenValue(),
//                generatedAccessToken.getIssuedAt(),
//                generatedAccessToken.getExpiresAt(),
//                registeredClient.getScopes()
//        );
//
//        // 4. Save authorization state
//        OAuth2Authorization authorization = OAuth2Authorization.withRegisteredClient(registeredClient)
//                .principalName(userAuth.getName())
//                .authorizationGrantType(nativeToken.getGrantType())
//                .token(accessToken)
//                .build();
//        this.authorizationService.save(authorization);
//
//        return new OAuth2AccessTokenAuthenticationToken(registeredClient, userAuth, accessToken);
//    }

    @Override
    public boolean supports(Class<?> authentication) {
        return OAuth2NativeLoginAuthenticationToken.class.isAssignableFrom(authentication);
    }

}
