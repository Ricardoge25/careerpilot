package com.careerpilot.common.health;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class VersionController {

    private final String name;
    private final String version;

    public VersionController(
        @Value("${spring.application.name}") String name,
        @Value("${app.version}") String version) {
        this.name = name;
        this.version = version;
    }

    @GetMapping("/version")
    public VersionResponse version() {
        return new VersionResponse(name, version);
    }

}
