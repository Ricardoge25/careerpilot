package com.careerpilot.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerpilot.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthRegistrationTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private UserRepository userRepository;

    // Each test starts with an empty table
    @BeforeEach
    void cleanDatabase() {
        userRepository.deleteAll();
    }

    @Test
    void registersUserStoringOnlyThePasswordHash() {
        MvcTestResult result = register("Ana@Example.com", "secret-password");

        assertThat(result).hasStatus(HttpStatus.CREATED);
        assertThat(result).bodyJson().extractingPath("$.email").isEqualTo("ana@example.com");
        assertThat(result).bodyJson().doesNotHavePath("$.password").doesNotHavePath("$.passwordHash");

        User saved = userRepository.findByEmail("ana@example.com").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("secret-password");
        assertThat(new BCryptPasswordEncoder().matches("secret-password", saved.getPasswordHash())).isTrue();
    }

    @Test
    void rejectsAlreadyRegisteredEmailWithConflict() {
        register("ana@example.com", "secret-password");

        MvcTestResult result = register("ANA@example.com", "another-password");

        assertThat(result).hasStatus(HttpStatus.CONFLICT);
        assertThat(result).hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(userRepository.count()).isEqualTo(1);
    }

    @Test
    void rejectsInvalidEmailAndShortPassword() {
        MvcTestResult result = register("not-an-email", "short");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().hasPath("$.errors.email").hasPath("$.errors.password");
        assertThat(userRepository.count()).isZero();
    }

    @Test
    void rejectsPasswordLongerThan72Bytes() {
        // 40 characters, but 80 bytes in UTF-8
        MvcTestResult result = register("ana@example.com", "ñ".repeat(40));

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(userRepository.count()).isZero();
    }

    private MvcTestResult register(String email, String password) {
        String json = """
				{"email": "%s", "password": "%s"}
				""".formatted(email, password);
        return mvc.post().uri("/api/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json)
            .exchange();
    }

}
