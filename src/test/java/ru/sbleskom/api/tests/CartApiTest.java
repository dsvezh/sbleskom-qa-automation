package ru.sbleskom.api.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import ru.sbleskom.api.ApiClient;
import ru.sbleskom.api.fixtures.CartFixture;
import ru.sbleskom.api.fixtures.ProductFixture;
import ru.sbleskom.api.fixtures.ProductFixture.AvailableVariant;
import ru.sbleskom.api.models.cart.AddToCartRequestModel;
import ru.sbleskom.api.models.cart.CartItemModel;
import ru.sbleskom.api.models.cart.CartResponseModel;
import ru.sbleskom.api.models.catalog.ProductVariantModel;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static java.net.HttpURLConnection.HTTP_OK;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("SBLESKOM")
@Feature("Корзина")
@Tag("api")
@DisplayName("API корзины")
class CartApiTest {
    private static final long NONEXISTENT_VARIANT_ID = Long.MAX_VALUE;

    private final ApiClient api = new ApiClient();
    private final ProductFixture products = new ProductFixture(api.catalog);

    @Test
    @Story("Получение пустой корзины нового гостя")
    @DisplayName("GET возвращает пустую корзину для нового гостя")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void guestCartShouldBeEmpty() {
        CartResponseModel cart = step("Запросить корзину нового гостя", api.cart::getCartV2);

        step("Проверить, что гостевая корзина пуста", () -> assertAll(
                () -> assertEquals(0, cart.itemsCount(), "Счётчик позиций новой корзины не равен нулю"),
                () -> assertTrue(cart.items().isEmpty(), "В новой корзине не должно быть позиций")));
    }

    @Test
    @Story("Добавление товара в корзину")
    @DisplayName("PATCH добавляет выбранный вариант товара в корзину")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void itemShouldBeAddedToCart() {
        AvailableVariant selection = step("Подобрать доступный вариант товара в каталоге",
                () -> products.findAvailableVariant("all"));
        ProductVariantModel variant = selection.variant();
        String expectedTitle = variant.title().isBlank()
                ? selection.productTitle()
                : "%s (%s)".formatted(selection.productTitle(), variant.title());
        AddToCartRequestModel request = new AddToCartRequestModel(variant.id(), 1);

        try (CartFixture fixture = step("Открыть новую гостевую корзину", () -> new CartFixture(api.cart))) {
            CartResponseModel cart = step("Добавить одну единицу товара", () -> api.cart.addItem(request));

            step("Проверить, что в корзине только выбранный вариант в запрошенном количестве", () -> {
                assertEquals(1, cart.items().size(), "В корзине должна быть одна позиция");
                CartItemModel item = cart.items().get(0);
                assertAll(
                        () -> assertEquals(1, cart.itemsCount(), "Счётчик позиций корзины"),
                        () -> assertEquals(variant.productId(), item.productId(), "ID товара"),
                        () -> assertEquals(variant.id(), item.variantId(), "ID варианта"),
                        () -> assertEquals(expectedTitle, item.title(), "Название позиции"),
                        () -> assertEquals(request.quantity(), item.quantity(), "Количество товара"),
                        () -> assertEquals(variant.price().stripTrailingZeros(),
                                item.salePrice().stripTrailingZeros(), "Цена продажи"));
            });
        }
    }

    @Test
    @Story("Получение добавленного товара в той же гостевой сессии")
    @DisplayName("GET возвращает ранее добавленный вариант в той же гостевой сессии")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldReturnPreviouslyAddedItem() {
        AvailableVariant selection = step("Подобрать доступный вариант товара в каталоге",
                () -> products.findAvailableVariant("all"));
        ProductVariantModel variant = selection.variant();
        String expectedTitle = variant.title().isBlank()
                ? selection.productTitle()
                : "%s (%s)".formatted(selection.productTitle(), variant.title());
        AddToCartRequestModel request = new AddToCartRequestModel(variant.id(), 1);

        try (CartFixture fixture = step("Открыть новую гостевую корзину", () -> new CartFixture(api.cart))) {
            step("Добавить выбранный вариант в корзину", () -> {
                api.cart.addItem(request);
            });

            CartResponseModel cart = step("Прочитать корзину в той же сессии", api.cart::getCartV2);

            step("Проверить, что в корзине только выбранный вариант в запрошенном количестве", () -> {
                assertEquals(1, cart.items().size(), "В корзине должна быть одна позиция");
                CartItemModel item = cart.items().get(0);
                assertAll(
                        () -> assertEquals(1, cart.itemsCount(), "Счётчик позиций корзины"),
                        () -> assertEquals(variant.productId(), item.productId(), "ID товара"),
                        () -> assertEquals(variant.id(), item.variantId(), "ID варианта"),
                        () -> assertEquals(expectedTitle, item.title(), "Название позиции"),
                        () -> assertEquals(request.quantity(), item.quantity(), "Количество товара"),
                        () -> assertEquals(variant.price().stripTrailingZeros(),
                                item.salePrice().stripTrailingZeros(), "Цена продажи"));
            });
        }
    }

    @Test
    @Story("Удаление товара из корзины")
    @DisplayName("DELETE удаляет выбранный вариант, и следующий GET возвращает пустую корзину")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void itemShouldBeDeletedFromCart() {
        AvailableVariant selection = step("Подобрать доступный вариант товара в каталоге",
                () -> products.findAvailableVariant("all"));
        ProductVariantModel variant = selection.variant();
        String expectedTitle = variant.title().isBlank()
                ? selection.productTitle()
                : "%s (%s)".formatted(selection.productTitle(), variant.title());
        AddToCartRequestModel request = new AddToCartRequestModel(variant.id(), 1);

        try (CartFixture fixture = step("Открыть новую гостевую корзину", () -> new CartFixture(api.cart))) {
            step("Добавить выбранный вариант и убедиться, что он появился в корзине", () -> {
                CartResponseModel beforeDeletion = api.cart.addItem(request);
                assertEquals(1, beforeDeletion.items().size(), "В корзине должна быть одна позиция");
                CartItemModel item = beforeDeletion.items().get(0);
                assertAll(
                        () -> assertEquals(1, beforeDeletion.itemsCount(), "Счётчик позиций корзины"),
                        () -> assertEquals(variant.productId(), item.productId(), "ID товара"),
                        () -> assertEquals(variant.id(), item.variantId(), "ID варианта"),
                        () -> assertEquals(expectedTitle, item.title(), "Название позиции"),
                        () -> assertEquals(request.quantity(), item.quantity(), "Количество товара"),
                        () -> assertEquals(variant.price().stripTrailingZeros(),
                                item.salePrice().stripTrailingZeros(), "Цена продажи"));
            });

            step("Удалить выбранный вариант и проверить, что DELETE вернул пустую корзину", () -> {
                CartResponseModel deleted = api.cart.deleteItem(variant.id());
                assertAll(
                        () -> assertEquals(0, deleted.itemsCount(), "Счётчик позиций после DELETE"),
                        () -> assertTrue(deleted.items().isEmpty(), "DELETE должен вернуть пустую корзину"));
            });

            step("Повторно прочитать корзину через GET и подтвердить, что она пуста", () -> {
                CartResponseModel afterDeletion = api.cart.getCartV2();
                assertAll(
                        () -> assertEquals(0, afterDeletion.itemsCount(), "Счётчик позиций после повторного GET"),
                        () -> assertTrue(afterDeletion.items().isEmpty(), "Удалённый вариант остался в корзине"));
            });
        }
    }

    @Test
    @Story("Добавление товара в корзину")
    @DisplayName("PATCH с несуществующим ID варианта не меняет корзину")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldNotChangeWhenAddingNonexistentVariant() {
        long variantId = step("Подобрать доступный вариант товара в каталоге",
                () -> products.findAvailableVariant("all").variant().id());

        try (CartFixture fixture = step("Открыть новую гостевую корзину", () -> new CartFixture(api.cart))) {
            CartResponseModel before = step("Добавить одну единицу товара и проверить исходное состояние корзины", () -> {
                api.cart.addItem(new AddToCartRequestModel(variantId, 1));
                CartResponseModel cart = api.cart.getCartV2();
                assertEquals(1, cart.items().size(), "В исходной корзине должна быть одна позиция");
                CartItemModel item = cart.items().get(0);
                assertAll(
                        () -> assertEquals(1, cart.itemsCount(), "Счётчик позиций исходной корзины"),
                        () -> assertEquals(variantId, item.variantId(), "ID добавленного варианта"),
                        () -> assertEquals(1, item.quantity(), "Исходное количество товара"));
                return cart;
            });

            Response response = step("Отправить PATCH с несуществующим ID варианта",
                    () -> api.cart.requestAddItem(new AddToCartRequestModel(NONEXISTENT_VARIANT_ID, 1)));

            CartResponseModel after = step("Повторно получить корзину в той же гостевой сессии", api.cart::getCartV2);
            step("Проверить ответ операции и состояние корзины", () -> {
                assertAll(
                        () -> assertEquals(HTTP_OK, response.statusCode(), "HTTP-статус PATCH"),
                        () -> assertEquals(before.itemsCount(), after.itemsCount(), "Счётчик позиций изменился"),
                        () -> assertEquals(before.items(), after.items(), "Состав или количество товаров изменились"),
                        () -> assertEquals(0, before.totalPrice().compareTo(after.totalPrice()),
                                "Итоговая сумма корзины изменилась"));
            });
        }
    }

    @Test
    @Story("Удаление товара из корзины")
    @DisplayName("DELETE варианта, которого нет в корзине, сохраняет добавленный товар")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldNotChangeWhenDeletingAbsentVariant() {
        long variantId = step("Подобрать доступный вариант товара для корзины",
                () -> products.findAvailableVariant("all").variant().id());
        long absentVariantId = step("Подобрать другой доступный вариант из каталога",
                () -> products.findAvailableVariant("all", variant -> variant.id() != variantId).variant().id());

        try (CartFixture fixture = step("Открыть новую гостевую корзину", () -> new CartFixture(api.cart))) {
            CartResponseModel before = step("Добавить одну единицу товара и проверить исходное состояние корзины", () -> {
                api.cart.addItem(new AddToCartRequestModel(variantId, 1));
                CartResponseModel cart = api.cart.getCartV2();
                assertEquals(1, cart.items().size(), "В исходной корзине должна быть одна позиция");
                CartItemModel item = cart.items().get(0);
                assertAll(
                        () -> assertEquals(1, cart.itemsCount(), "Счётчик позиций исходной корзины"),
                        () -> assertEquals(variantId, item.variantId(), "ID добавленного варианта"),
                        () -> assertEquals(1, item.quantity(), "Исходное количество товара"));
                return cart;
            });

            Response response = step("Удалить вариант, которого нет в корзине",
                    () -> api.cart.requestDeleteItem(absentVariantId));

            CartResponseModel after = step("Повторно получить корзину в той же гостевой сессии", api.cart::getCartV2);
            step("Проверить ответ операции и состояние корзины", () -> {
                assertAll(
                        () -> assertEquals(HTTP_OK, response.statusCode(), "HTTP-статус DELETE"),
                        () -> assertEquals(before.itemsCount(), after.itemsCount(), "Счётчик позиций изменился"),
                        () -> assertEquals(before.items(), after.items(), "Состав или количество товаров изменились"),
                        () -> assertEquals(0, before.totalPrice().compareTo(after.totalPrice()),
                                "Итоговая сумма корзины изменилась"));
            });
        }
    }
}
