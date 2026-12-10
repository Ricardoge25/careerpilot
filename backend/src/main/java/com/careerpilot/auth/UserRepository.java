package com.careerpilot.auth;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    // Spring Data builds the query from the method name
    Optional<User> findByEmail(String email);
}
