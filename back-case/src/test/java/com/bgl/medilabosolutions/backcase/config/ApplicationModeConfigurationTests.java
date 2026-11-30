package com.bgl.medilabosolutions.backcase.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;

class ApplicationModeConfigurationTests {

    @TempDir
    Path directory;

    @Test
    void importsDotenvAndAllowsEnvironmentOverrides() throws IOException {
        Path dotenv = directory.resolve(".env");
        Files.writeString(dotenv, "APP_MODE=MOCKUP\n");

        try (var context = application().run(
                "--spring.config.import=file:" + dotenv + "[.properties]")) {
            ConfigurableEnvironment environment = context.getEnvironment();
            assertThat(environment.getPropertySources().stream()
                    .filter(source -> source.getName().contains(dotenv.toString()))
                    .anyMatch(source -> "MOCKUP".equals(source.getProperty("APP_MODE")))).isTrue();
            assertThat(environment.getProperty("app.mode"))
                    .isEqualTo(environment.getProperty("APP_MODE", "PROD"));
        }

        try (var context = application().run(
                "--spring.config.import=file:" + dotenv + "[.properties]", "--APP_MODE=PROD")) {
            assertThat(context.getEnvironment().getProperty("app.mode")).isEqualTo("PROD");
        }
    }

    @Test
    void missingDotenvIsOptionalAndDefaultsToProduction() {
        try (var context = application().run(
                "--spring.config.import=optional:file:" + directory.resolve(".env") + "[.properties]")) {
            ConfigurableEnvironment environment = context.getEnvironment();
            assertThat(environment.getProperty("app.mode"))
                    .isEqualTo(environment.getProperty("APP_MODE", "PROD"));
        }
    }

    private SpringApplicationBuilder application() {
        return new SpringApplicationBuilder(TestConfiguration.class)
                .web(WebApplicationType.NONE);
    }

    @Configuration(proxyBeanMethods = false)
    static class TestConfiguration {
    }
}
