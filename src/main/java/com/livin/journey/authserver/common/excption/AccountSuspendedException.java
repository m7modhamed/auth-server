package com.livin.journey.authserver.common.excption;

import org.springframework.security.authentication.LockedException;

public class AccountSuspendedException extends LockedException {

    public AccountSuspendedException(String message) {
        super(message);
    }
}


