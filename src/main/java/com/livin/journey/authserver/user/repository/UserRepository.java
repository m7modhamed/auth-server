package com.livin.journey.authserver.user.repository;

import com.livin.journey.authserver.user.domain.AppUser;
import com.livin.journey.authserver.user.domain.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    Page<AppUser> findByRoleIn(Collection<Role> roles, Pageable pageable);

    long countByRoleIn(Collection<Role> roles);

}