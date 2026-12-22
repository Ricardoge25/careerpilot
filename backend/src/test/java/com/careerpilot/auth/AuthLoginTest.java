package com.careerpilot.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import com.careerpilot.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import java.nio.charset.StandardCharsets;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class AuthLoginTest {

    private static final String EMAIL = "ana@example.com";
    private static final String PASSWORD = "secret-password";

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private UserRepository userRepository;

    // Each test starts with one registered user
    @BeforeEach
    void registerUser() {
        userRepository.deleteAll();
        assertThat(post("/api/auth/register", EMAIL, PASSWORD)).hasStatus(HttpStatus.CREATED);
    }

    @Test
    void returnsBearerTokenForValidCredentials() {
        // The email is normalized, as in registration
        MvcTestResult result = login("Ana@Example.com", PASSWORD);

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.accessToken").asString().isNotBlank();
        assertThat(result).bodyJson().extractingPath("$.tokenType").isEqualTo("Bearer");
        assertThat(result).bodyJson().extractingPath("$.expiresIn").isEqualTo(7200);
    }

    @Test
    void rejectsWrongPasswordWithUnauthorized() {
        MvcTestResult result = login(EMAIL, "wrong-password");

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(result).hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Email o contraseña incorrectos");
    }

    @Test
    void rejectsUnknownEmailWithTheSameMessage() {
        // Same answer as a wrong password: nobody can find out which emails exist
        MvcTestResult result = login("nobody@example.com", PASSWORD);

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
        assertThat(result).bodyJson().extractingPath("$.detail").isEqualTo("Email o contraseña incorrectos");
    }

    @Test
    void rejectsBlankFieldsWithBadRequest() {
        MvcTestResult result = login("", "");

        assertThat(result).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(result).bodyJson().hasPath("$.errors.email").hasPath("$.errors.password");
    }

    @Test
    void meRejectsRequestWithoutToken() {
        MvcTestResult result = mvc.get().uri("/api/auth/me").exchange();

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void meRejectsTamperedToken() {
        // Changing a single character breaks the signature
        MvcTestResult result = me(validToken() + "x");

        assertThat(result).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void meReturnsCurrentUserWithValidToken() {
        MvcTestResult result = me(validToken());

        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.email").isEqualTo(EMAIL);
        assertThat(result).bodyJson().extractingPath("$.id").isNotNull();
    }

    @Test
    void healthStaysPublic() {
        assertThat(mvc.get().uri("/api/health").exchange()).hasStatusOk();
    }

    private String validToken() {
        MvcTestResult result = login(EMAIL, PASSWORD);
        assertThat(result).hasStatusOk();
        // JsonPath reads one value out of the JSON text, so the bytes become a String first
        String body = new String(result.getResponse().getContentAsByteArray(), StandardCharsets.UTF_8);
        return JsonPath.read(body, "$.accessToken");
    }

    private MvcTestResult me(String token) {
        return mvc.get().uri("/api/auth/me")
            .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
            .exchange();
    }

    private MvcTestResult login(String email, String password) {
        return post("/api/auth/login", email, password);
    }

    private MvcTestResult post(String uri, String email, String password) {
        String json = """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
        return mvc.post().uri(uri)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json)
            .exchange();
    }
}