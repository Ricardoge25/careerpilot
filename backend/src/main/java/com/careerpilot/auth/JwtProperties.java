package com.careerpilot.auth;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

// Values under "app.jwt" in application.yaml
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, Duration expiration) {
  
  // HS256 needs a key of at least 256 bits (32 bytes): fail at startup, not at login
  public JwtProperties {
    if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalArgumentException("app.jwt.secret (JWT_SECRET) must have at least 32 bytes");
    }
  }
}
