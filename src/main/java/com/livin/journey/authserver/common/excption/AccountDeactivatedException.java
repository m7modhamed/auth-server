package com.livin.journey.authserver.common.excption;

import org.springframework.security.authentication.DisabledException;

public class AccountDeactivatedException extends DisabledException {

    public AccountDeactivatedException(String message) {
        super(message);
    }
}