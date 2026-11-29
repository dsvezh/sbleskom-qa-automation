package ru.sbleskom.api.models.chat;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;

import java.util.UUID;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record ChatRequestModel(
        String message,
        String displayText,
        UUID sessionId,
        UUID requestId
) {}
