package com.careerpilot.auth;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
  
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final TokenService tokenService;
  // A real BCrypt hash used when the email does not exist (see login)
  private final String dummyHash;
  
  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.tokenService = tokenService;
    this.dummyHash = passwordEncoder.encode("not-a-real-password");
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

  public LoginResponse login(LoginRequest request) {
    String email = User.normalizeEmail(request.email());
    User user = userRepository.findByEmail(email).orElse(null);

    // BCrypt is slow on purpose. If we skipped it for unknown emails, those requests would
    // answer faster and an attacker could measure the time to find out which emails exist.
    String hash = (user != null) ? user.getPasswordHash() : dummyHash;
    boolean passwordMatches = passwordEncoder.matches(request.password(), hash);

    if (user == null || !passwordMatches) {
      throw new InvalidCredentialsException();
    }
    return tokenService.issueFor(user);
  }
}
