package com.careerpilot.common.web;

// Any "this already exists" error: answered with 409 Conflict
public class ConflictException extends RuntimeException {
  
  public ConflictException(String message) {
    super(message);
  }
}
