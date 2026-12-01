package ru.sbleskom.api;

import io.qameta.allure.Step;
import ru.sbleskom.api.models.chat.ChatRequestModel;
import ru.sbleskom.api.models.chat.ChatResponseModel;

import static io.restassured.RestAssured.given;
import static ru.sbleskom.api.specs.chat.ChatSpec.CHAT_REQUEST_SPEC;
import static ru.sbleskom.api.specs.chat.ChatSpec.SUCCESSFUL_CHAT_RESPONSE;

public class ChatApi {
    @Step("Отправка сообщения POST /website-chat")
    public ChatResponseModel sendMessage(ChatRequestModel request) {
        return given(CHAT_REQUEST_SPEC)
                .body(request)
                .when()
                .post("/website-chat")
                .then()
                .spec(SUCCESSFUL_CHAT_RESPONSE)
                .extract()
                .as(ChatResponseModel.class);
    }

    @Step("Получить HTTP-статус POST /website-chat")
    public int sendMessageForStatus(ChatRequestModel request) {
        return given(CHAT_REQUEST_SPEC)
                .body(request)
                .when()
                .post("/website-chat")
                .statusCode();
    }
}
