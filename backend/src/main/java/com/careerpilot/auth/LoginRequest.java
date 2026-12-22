package com.careerpilot.auth;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "El email es obligatorio")
    @Size(max = 254, message = "El email es demasiado largo")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(max = 72, message = "La contraseña es demasiad larga")
    String password
  ) {
    // BCrypt only reads 72 bytes, and some characters use more than one
    @AssertTrue(message = "La contraseña es demasiado larga")
    public boolean isPasswordWithinBcryptLimit() {
      return password == null || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
  }