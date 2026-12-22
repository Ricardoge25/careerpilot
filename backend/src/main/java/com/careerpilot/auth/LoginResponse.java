package com.careerpilot.auth;

public record LoginResponse(String accessToken, String tokenType, long expiresIn) {

}
