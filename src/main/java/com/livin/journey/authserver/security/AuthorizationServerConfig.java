package com.livin.journey.authserver.security;

import com.livin.journey.authserver.security.mobile.OAuth2NativeLoginAuthenticationConverter;
import com.livin.journey.authserver.security.mobile.OAuth2NativeLoginAuthenticationProvider;
import com.livin.journey.authserver.security.oauth2.PublicClientRefreshTokenAuthenticationConverter;
import com.livin.journey.authserver.security.oauth2.PublicClientRefreshTokenAuthenticationProvider;
import com.livin.journey.authserver.security.oauth2.PublicClientRefreshTokenGenerator;
import com.livin.journey.authserver.user.domain.AppUser;
import com.livin.journey.authserver.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.server.authorization.InMemoryOAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2AuthorizationService;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.config.annotation.web.configurers.OAuth2AuthorizationServerConfigurer;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.AuthorizationServerSettings;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;
import org.springframework.security.oauth2.server.authorization.token.DelegatingOAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2AccessTokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.beans.factory.annotation.Value;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Configuration
@RequiredArgsConstructor
public class AuthorizationServerConfig {

    private final UserRepository userRepository;

    @Value("${app.token.access-token-validity:15}")
    private long accessTokenValidity;

    @Value("${app.token.refresh-token-validity:60}")
    private long refreshTokenValidity;

    @Bean
    @Order(1)
    public SecurityFilterChain authorizationServerSecurityFilterChain(
            HttpSecurity http,
            RegisteredClientRepository registeredClientRepository,
            // 1. Inject the required Spring security components for the custom provider
            OAuth2AuthorizationService authorizationService,
            OAuth2TokenGenerator<?> tokenGenerator,
            AuthenticationManager authenticationManager) throws Exception {

        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = OAuth2AuthorizationServerConfigurer.authorizationServer();
        RequestMatcher endpointsMatcher = authorizationServerConfigurer.getEndpointsMatcher();

        http.securityMatcher(endpointsMatcher)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/oauth2/token").permitAll()
                        .anyRequest().authenticated())
                .with(authorizationServerConfigurer, configurer -> configurer
                        .oidc(Customizer.withDefaults())

                        // 2. Configure the Token Endpoint to recognize your native login request
                        .tokenEndpoint(tokenEndpoint -> tokenEndpoint
                                .accessTokenRequestConverter(new OAuth2NativeLoginAuthenticationConverter())
                                .authenticationProvider(new OAuth2NativeLoginAuthenticationProvider(
                                        authorizationService, tokenGenerator, registeredClientRepository, authenticationManager))
                        )

                        .clientAuthentication(clientAuthentication -> clientAuthentication
                                .authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter())
                                .authenticationProvider(
                                        new PublicClientRefreshTokenAuthenticationProvider(registeredClientRepository))));

        http.sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
        );
        http.cors(Customizer.withDefaults());
        http.csrf(csrf -> csrf.ignoringRequestMatchers(endpointsMatcher));
        http.exceptionHandling(
                exceptions -> exceptions.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));
        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }

//    @Bean
//    @Order(1)
//    public SecurityFilterChain authorizationServerSecurityFilterChain(HttpSecurity http,
//                                                                      RegisteredClientRepository registeredClientRepository) throws Exception {
//        OAuth2AuthorizationServerConfigurer authorizationServerConfigurer = OAuth2AuthorizationServerConfigurer.authorizationServer();
//        RequestMatcher endpointsMatcher = authorizationServerConfigurer.getEndpointsMatcher();
//        http.securityMatcher(endpointsMatcher)
//                .authorizeHttpRequests(authorize -> authorize.anyRequest().authenticated())
//                .with(authorizationServerConfigurer, configurer -> configurer.oidc(Customizer.withDefaults())
//                        .clientAuthentication(clientAuthentication -> clientAuthentication
//                                .authenticationConverter(new PublicClientRefreshTokenAuthenticationConverter())
//                                .authenticationProvider(
//                                        new PublicClientRefreshTokenAuthenticationProvider(registeredClientRepository))));
//        http.sessionManagement(session -> session
//                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
//        );
//        http.cors(Customizer.withDefaults());
//        http.csrf(csrf -> csrf.ignoringRequestMatchers(endpointsMatcher));
//        http.exceptionHandling(
//                exceptions -> exceptions.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")));
//        http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
//        return http.build();
//    }

    @Bean
    public OAuth2AuthorizationService authorizationService() {
        // For local/testing development. Use JdbcOAuth2AuthorizationService in production.
        return new InMemoryOAuth2AuthorizationService();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
        authenticationProvider.setUserDetailsService(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public TokenSettings tokenSettings() {
        return TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(accessTokenValidity)).build();
    }

    @Bean
    public RegisteredClientRepository registeredClientRepository() {

        RegisteredClient spaClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("angular-spa")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("http://localhost:4200/login/oauth2/code/angular-spa")
                .scope(OidcScopes.OPENID)
                .scope("profile")
                .scope("email")
                .scope("offline_access")
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(accessTokenValidity))
                        .refreshTokenTimeToLive(Duration.ofMinutes(refreshTokenValidity))
                        .reuseRefreshTokens(false) // IMPORTANT: enables rotation
                        .build())
                .build();

        RegisteredClient mobileNativeClient = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("mobile-native-app")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE) // Public client
                // Define your custom grant type string
                .authorizationGrantType(new AuthorizationGrantType("native-login"))
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUri("myapp://oauth2/callback") // Still good practice to keep
                .scope(OidcScopes.OPENID)
                .scope("read")
                .tokenSettings(TokenSettings.builder()
                        .accessTokenTimeToLive(Duration.ofMinutes(accessTokenValidity)) // Short lifespan for security
                        .refreshTokenTimeToLive(Duration.ofDays(refreshTokenValidity))   // Long lifespan for mobile usability
                        .reuseRefreshTokens(false)                    // FALSE activates Refresh Token Rotation!
                        .build())
                .clientSettings(ClientSettings.builder()
                        .requireProofKey(true)                         // Mandates PKCE constraints
                        .build())
                .build();


        return new InMemoryRegisteredClientRepository(spaClient, mobileNativeClient);
    }

    @Bean
    public AuthorizationServerSettings authorizationServerSettings() {
        return AuthorizationServerSettings.builder().build();
    }

    @Bean
    public OAuth2TokenGenerator<?> tokenGenerator(JwtEncoder jwtEncoder,
                                                  OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer) {
        JwtGenerator jwtGenerator = new JwtGenerator(jwtEncoder);
        jwtGenerator.setJwtCustomizer(jwtTokenCustomizer);
        return new DelegatingOAuth2TokenGenerator(
                jwtGenerator, new OAuth2AccessTokenGenerator(), new PublicClientRefreshTokenGenerator());
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> jwtTokenCustomizer() {
        return context -> {
            if (!OAuth2TokenType.ACCESS_TOKEN.equals(context.getTokenType())) {
                return;
            }

            String username = context.getPrincipal().getName();
            AppUser user = userRepository.findByUsername(username).orElse(null);
            if (user == null) {
                return;
            }

            context.getClaims().claim("username", user.getUsername());
            context.getClaims().claim("user_id", user.getId());
            context.getClaims().claim("role", user.getRole().name());
            context.getClaims().claim("roles", List.of(user.getRole().name()));
            context.getClaims().claim("active", user.isActive());
            context.getClaims().claim("suspend", user.isSuspend());
        };
    }
}