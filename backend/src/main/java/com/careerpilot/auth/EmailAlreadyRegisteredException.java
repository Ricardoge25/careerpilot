package com.careerpilot.auth;

import com.careerpilot.common.web.ConflictException;

public class EmailAlreadyRegisteredException extends ConflictException {

    public EmailAlreadyRegisteredException() {
        super("Ya existe una cuenta con ese email");
    }
}