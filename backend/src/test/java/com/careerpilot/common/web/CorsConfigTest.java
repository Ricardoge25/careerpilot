package com.careerpilot.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.careerpilot.common.health.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.careerpilot.auth.JwtConfig;
import com.careerpilot.auth.SecurityConfig;
import org.springframework.context.annotation.Import;

@WebMvcTest(HealthController.class)
@Import({SecurityConfig.class, JwtConfig.class})
class CorsConfigTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void allowsRequestsFromTheFrontendOrigin() {
        var result = mvc.get().uri("/api/health")
            .header(HttpHeaders.ORIGIN, "http://localhost:4200")
            .exchange();

        assertThat(result)
            .hasStatusOk()
            .hasHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200");
    }

    @Test
    void rejectsRequestsFromUnknownOrigins() {
        var result = mvc.get().uri("/api/health")
            .header(HttpHeaders.ORIGIN, "https:unknown.example")
            .exchange();

        assertThat(result).hasStatus(HttpStatus.FORBIDDEN);
    }
}
