package com.careerpilot.common.health;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import com.careerpilot.auth.JwtConfig;
import com.careerpilot.auth.SecurityConfig;
import org.springframework.context.annotation.Import;

@WebMvcTest(VersionController.class)
@Import({SecurityConfig.class, JwtConfig.class})
public class VersionControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void versionReturnsNameAndVersion() {
        // Arrange + Act
        var result = mvc.get().uri("/api/version").exchange();

        // Assertk
        assertThat(result).hasStatusOk();
        assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("careerpilot-backend");
        // añade aquí la comprobación del otro campo
        assertThat(result).bodyJson().extractingPath("$.version").isEqualTo("0.0.1-SNAPSHOT");
    }
}
