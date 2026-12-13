package ru.sbleskom.web.tests;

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
import ru.sbleskom.api.models.cart.AddToCartRequestModel;
import ru.sbleskom.api.models.catalog.ProductVariantModel;
import ru.sbleskom.web.helpers.SessionHelper;
import ru.sbleskom.web.pages.CartPage;

import java.math.BigDecimal;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;

@Epic("SBLESKOM")
@Feature("Корзина")
@Tag("ui")
@DisplayName("Корзина")
public class CartPageTest extends TestBase {
    private final ApiClient api = new ApiClient();
    private final ProductFixture products = new ProductFixture(api.catalog);
    private final CartPage cartPage = new CartPage();

    @Test
    @Story("Отображение товара в корзине")
    @DisplayName("Корзина показывает название, выбранный вариант, цену и количество товара")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldDisplayAddedProduct() {
        ProductFixture.AvailableVariant selection = step("Подобрать товар в наличии",
                () -> products.findAvailableVariant("all"));
        ProductVariantModel variant = selection.variant();
        String expectedPrice = formatPrice(variant.price());

        try (CartFixture fixture = new CartFixture(api.cart)) {
            api.cart.addItem(new AddToCartRequestModel(variant.id(), 1));
            step("Передать гостевую сессию в браузер", () -> SessionHelper.transferToBrowser(api.cart.cookies));

            cartPage.openCartPage()
                    .shouldHaveCartOpened("Корзина")
                    .shouldHavePaidItemCount(1)
                    .shouldHaveProductInCart(String.valueOf(variant.productId()), selection.productTitle(), 1)
                    .shouldHaveVariantTotal(variant.id(), expectedPrice);
        }
    }

    @Test
    @Story("Отображение товаров в корзине")
    @DisplayName("Корзина показывает два разных товара с верными названиями, вариантами, ценами и количеством")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldDisplayMultipleProducts() {
        List<ProductFixture.AvailableVariant> selections = step("Подобрать два разных товара в наличии", () -> {
            var first = products.findAvailableVariant("all");
            var second = products.findAvailableVariant("all",
                    variant -> variant.productId() != first.variant().productId());
            return List.of(first, second);
        });

        try (CartFixture fixture = new CartFixture(api.cart)) {
            for (var selection : selections) {
                api.cart.addItem(new AddToCartRequestModel(selection.variant().id(), 1));
            }
            step("Передать гостевую сессию в браузер", () -> SessionHelper.transferToBrowser(api.cart.cookies));

            cartPage.openCartPage()
                    .shouldHaveCartOpened("Корзина")
                    .shouldHavePaidItemCount(2);
            for (var selection : selections) {
                ProductVariantModel variant = selection.variant();
                String expectedPrice = formatPrice(variant.price());
                cartPage.shouldHaveProductInCart(String.valueOf(variant.productId()), selection.productTitle(), 1)
                        .shouldHaveVariantTotal(variant.id(), expectedPrice);
            }
        }
    }

    @Test
    @Story("Изменение количества товара в корзине")
    @DisplayName("При увеличении количества с одной до двух единиц пересчитываются сумма позиции и итог корзины")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void productQuantityShouldIncrease() {
        ProductVariantModel variant = step("Подобрать товар с остатком не менее двух единиц",
                () -> products.findAvailableVariant("all", item -> item.quantity() >= 2 && item.price().signum() > 0)
                        .variant());
        String unitPrice = formatPrice(variant.price());
        String expectedTotal = formatPrice(variant.price().multiply(BigDecimal.valueOf(2)));

        try (CartFixture fixture = new CartFixture(api.cart)) {
            api.cart.addItem(new AddToCartRequestModel(variant.id(), 1));
            step("Передать гостевую сессию в браузер", () -> SessionHelper.transferToBrowser(api.cart.cookies));

            cartPage.openCartPage()
                    .shouldHaveCartOpened("Корзина")
                    .shouldHaveVariantQuantity(variant.id(), 1)
                    .shouldHaveVariantTotal(variant.id(), unitPrice)
                    .shouldHaveCartTotal(unitPrice);

            cartPage.increaseQuantity(variant.id())
                    .shouldHaveVariantQuantity(variant.id(), 2)
                    .shouldHaveVariantTotal(variant.id(), expectedTotal)
                    .shouldHaveCartTotal(expectedTotal)
                    .shouldHavePaidItemCount(1);
        }
    }

    private static String formatPrice(BigDecimal price) {
        return price.stripTrailingZeros().toPlainString() + " руб";
    }
}
