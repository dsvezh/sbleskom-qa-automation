package ru.sbleskom.api.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.sbleskom.api.ApiClient;
import ru.sbleskom.api.models.chat.ChatRequestModel;
import ru.sbleskom.api.models.chat.ChatResponseModel;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("SBLESKOM")
@Feature("Чат")
@Tag("api")
@DisplayName("API чата")
class ChatApiTest {
    private final ApiClient api = new ApiClient();

    @Test
    @Story("Отправка сообщения в чат")
    @DisplayName("Бот отвечает на сообщение «Добрый день!»")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void botShouldReplyToGreeting() {
        String greeting = "Добрый день!";
        ChatRequestModel request = new ChatRequestModel(greeting, greeting, UUID.randomUUID(), UUID.randomUUID());
        ChatResponseModel response = api.chat.sendMessage(request);

        step("Проверить ответ бота", () -> assertAll(
                () -> assertEquals("Здравствуйте! Чем могу помочь вам сегодня?", response.reply(), "Текст ответа"),
                () -> assertEquals("bot", response.supportState(), "Состояние поддержки")));
    }

    @ParameterizedTest(name = "message = \"{0}\"")
    @ValueSource(strings = {"", " "})
    @Story("Отправка сообщения в чат")
    @DisplayName("Чат возвращает HTTP 400 для пустого сообщения или одного пробела")
    @Owner("d.svezhov")
    void shouldRejectBlankMessage(String message) {
        ChatRequestModel request = new ChatRequestModel(
                message, "Добрый день!", UUID.randomUUID(), UUID.randomUUID());

        int statusCode = api.chat.sendMessageForStatus(request);

        step("Проверить HTTP-статус ответа", () -> assertEquals(HTTP_BAD_REQUEST, statusCode));
    }
}
