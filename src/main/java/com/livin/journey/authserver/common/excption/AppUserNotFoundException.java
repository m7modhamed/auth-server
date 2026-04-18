package com.livin.journey.authserver.common.excption;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

public class AppUserNotFoundException extends UsernameNotFoundException {

    public AppUserNotFoundException(String message) {
        super(message);
    }
}


