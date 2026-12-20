package com.example.taskmanager.config;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.UUID;

@Validated
@ConfigurationProperties("app.local-user")
public record LocalUserProperties(@NotNull UUID id) {
}
