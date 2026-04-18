package com.livin.journey.authserver.security;

import com.livin.journey.authserver.common.excption.AccountDeactivatedException;
import com.livin.journey.authserver.common.excption.AccountSuspendedException;
import com.livin.journey.authserver.common.excption.AppUserNotFoundException;
import com.livin.journey.authserver.user.domain.AppUser;
import com.livin.journey.authserver.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppUserNotFoundException("User not found"));

        if (user.isSuspend()) {
            throw new AccountSuspendedException("Account is suspended");
        }
        if (!user.isActive()) {
            throw new AccountDeactivatedException("Account is deactivated");
        }

        return User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities(authorities(user))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(!user.isActive())
                .build();
    }

    private List<GrantedAuthority> authorities(AppUser user) {
        return List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }
}