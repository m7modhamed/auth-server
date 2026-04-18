package com.livin.journey.authserver.security;

import com.livin.journey.authserver.security.handler.CustomAuthenticationFailureHandler;
import com.livin.journey.authserver.security.handler.CustomAuthenticationSuccessHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.Collection;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class ResourceServerConfig {

    private final CustomUserDetailsService userDetailsService;
    private final CustomAuthenticationSuccessHandler successHandler;
    private final CustomAuthenticationFailureHandler failureHandler;

    @Bean
    @Order(2)
    public SecurityFilterChain resourceServerSecurityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(
                authorize -> authorize.requestMatchers("/error", "/login", "/login/**", "/logout", "/h2-console/**",
                                "/default-ui.css", "/favicon.ico").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/stats")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN_VIEW_ONLY")
                        .requestMatchers(HttpMethod.GET, "/api/users/members", "/api/users/admins", "/api/users/*")
                        .hasAnyRole("SUPER_ADMIN", "ADMIN_VIEW_ONLY")
                        .requestMatchers(HttpMethod.PATCH, "/api/users/*/status").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users/*/reset-password").hasRole("SUPER_ADMIN")
                        .anyRequest().authenticated());

        http.oauth2ResourceServer(
                oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        http.formLogin(form -> form.loginPage("/login").successHandler(successHandler).failureHandler(failureHandler));
        http.logout(logout -> logout.logoutUrl("/logout").invalidateHttpSession(true).clearAuthentication(true)
                .deleteCookies("JSESSIONID"));
        http.userDetailsService(userDetailsService);
        http.cors(Customizer.withDefaults());
        http.csrf(AbstractHttpConfigurer::disable);
        http.headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin));

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Collection<String> roles = jwt.getClaimAsStringList("roles");
            if (roles == null || roles.isEmpty()) {
                return authoritiesConverter.convert(jwt);
            }
            return roles.stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)).collect(Collectors.toList());
        });
        return converter;
    }
}