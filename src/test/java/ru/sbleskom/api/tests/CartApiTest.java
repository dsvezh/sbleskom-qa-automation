package ru.sbleskom.api.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.Story;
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
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("SBLESKOM")
@Feature("Корзина")
@Tag("api")
@DisplayName("API корзины")
class CartApiTest {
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
}
