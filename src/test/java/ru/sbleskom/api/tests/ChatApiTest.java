package ru.sbleskom.api.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import ru.sbleskom.api.ApiClient;
import ru.sbleskom.api.models.chat.ChatRequestModel;
import ru.sbleskom.api.models.chat.ChatResponseModel;

import java.util.UUID;

import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Epic("SBLESKOM")
@Feature("Чат")
@Tag("api")
@DisplayName("API чата")
class ChatApiTest {
    private final ApiClient api = new ApiClient();

    @Test
    @DisplayName("Бот отвечает на сообщение «Добрый день!»")
    void botShouldReplyToGreeting() {
        String greeting = "Добрый день!";
        ChatRequestModel request = new ChatRequestModel(greeting, greeting, UUID.randomUUID(), UUID.randomUUID());
        ChatResponseModel response = api.chat.sendMessage(request);

        step("Проверить ответ бота", () -> assertAll(
                () -> assertEquals("Здравствуйте! Чем могу помочь вам сегодня?", response.reply(), "Текст ответа"),
                () -> assertEquals("bot", response.supportState(), "Состояние поддержки")));
    }
}
