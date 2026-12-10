package com.careerpilot.auth;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  
  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public RegisterResponse register(RegisterRequest request) {
    String email = User.normalizeEmail(request.email());
    if (userRepository.existsByEmail(email)) {
      throw new EmailAlreadyRegisteredException();
    }

    User user = new User(email, passwordEncoder.encode(request.password()));
    try {
      User saved = userRepository.saveAndFlush(user);
      return new RegisterResponse(saved.getId(), saved.getEmail());
    } catch (DataIntegrityViolationException exception) {
      // Two simultaneous requests: the unique constraint stops the second one
      throw new EmailAlreadyRegisteredException();
    }
  }
}
