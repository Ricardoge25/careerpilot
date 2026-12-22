package com.careerpilot.auth;

import com.careerpilot.common.web.UnauthorizedException;

public class InvalidCredentialsException extends UnauthorizedException {

  // One message for "unknown email" and "wrong password": never reveal which one failed
  public InvalidCredentialsException() {
    super("Email o contraseña incorrectos");
  }
}