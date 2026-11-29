package ru.sbleskom.api.specs.chat;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static ru.sbleskom.api.specs.BaseSpec.BASE_REQUEST_SPEC;
import static ru.sbleskom.api.specs.BaseSpec.successfulJsonResponse;

public final class ChatSpec {
    private static final String CHAT_BASE_URI = "https://curly-fire-7064.fedorenkodaniil7777.workers.dev";

    public static final RequestSpecification CHAT_REQUEST_SPEC = new RequestSpecBuilder()
            .addRequestSpecification(BASE_REQUEST_SPEC)
            .setBaseUri(CHAT_BASE_URI)
            .setContentType(JSON)
            .build();

    public static final ResponseSpecification SUCCESSFUL_CHAT_RESPONSE = successfulJsonResponse()
            .expectBody(matchesJsonSchemaInClasspath("schemas/chat/website-chat-response.json"))
            .build();
}
