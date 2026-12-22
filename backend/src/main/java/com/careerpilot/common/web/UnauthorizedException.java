package com.careerpilot.common.web;

// Any "who are you?" error: answered with 401 Unauthorized
public class UnauthorizedException extends RuntimeException {
  
  public UnauthorizedException(String message) {
    super(message);
  }
}
