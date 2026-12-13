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
import ru.sbleskom.api.fixtures.ProductFixture.AvailableVariant;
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
        AvailableVariant selection = selectProduct(1);
        ProductVariantModel variant = selection.variant();
        String expectedPrice = formatPrice(variant.price());

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selection);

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
        List<AvailableVariant> selections = selectTwoProducts();

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selections.get(0), selections.get(1));
            cartPage.openCartPage();
            checkCartProducts(selections);
        }
    }

    @Test
    @Story("Изменение количества товара в корзине")
    @DisplayName("При увеличении количества с одной до двух единиц пересчитываются сумма позиции и итог корзины")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void productQuantityShouldIncrease() {
        AvailableVariant selection = selectProduct(2);
        ProductVariantModel variant = selection.variant();
        String unitPrice = formatPrice(variant.price());
        String expectedTotal = formatPrice(variant.price().multiply(BigDecimal.valueOf(2)));

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selection);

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

    @Test
    @Story("Изменение количества товара в корзине")
    @DisplayName("При уменьшении количества с двух до одной единицы пересчитываются сумма позиции и итог корзины")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void productQuantityShouldDecrease() {
        AvailableVariant selection = selectProduct(2);
        ProductVariantModel variant = selection.variant();
        String initialTotal = formatPrice(variant.price().multiply(BigDecimal.valueOf(2)));
        String unitPrice = formatPrice(variant.price());

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(2, selection);
            cartPage.openCartPage()
                    .shouldHaveCartOpened("Корзина")
                    .shouldHaveVariantQuantity(variant.id(), 2)
                    .shouldHaveVariantTotal(variant.id(), initialTotal)
                    .shouldHaveCartTotal(initialTotal);

            cartPage.decreaseQuantity(variant.id())
                    .shouldHaveVariantQuantity(variant.id(), 1)
                    .shouldHaveVariantTotal(variant.id(), unitPrice)
                    .shouldHaveCartTotal(unitPrice)
                    .shouldHavePaidItemCount(1);
        }
    }

    @Test
    @Story("Удаление товара из корзины")
    @DisplayName("После удаления единственного товара отображается пустая корзина")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldBeEmptyAfterProductDeletion() {
        AvailableVariant selection = selectProduct(1);
        long variantId = selection.variant().id();

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selection);
            cartPage.openCartPage()
                    .shouldHaveCartOpened("Корзина")
                    .shouldHavePaidItemCount(1)
                    .shouldHaveVariantQuantity(variantId, 1);

            cartPage.removeVariant(variantId)
                    .shouldBeEmpty("Ваша корзина пуста");
        }
    }

    @Test
    @Story("Удаление товара из корзины")
    @DisplayName("При удалении одного из двух товаров второй остаётся в корзине и итог пересчитывается")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void remainingProductShouldStayAfterDeletion() {
        List<AvailableVariant> selections = selectTwoProducts();
        ProductVariantModel removed = selections.get(0).variant();
        AvailableVariant remaining = selections.get(1);
        ProductVariantModel variant = remaining.variant();
        String expectedTotal = formatPrice(variant.price());

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selections.get(0), remaining);
            cartPage.openCartPage();
            checkCartProducts(selections);
            cartPage.shouldHaveCartTotal(formatPrice(removed.price().add(variant.price())));

            cartPage.removeVariant(removed.id())
                    .shouldNotHaveVariant(removed.id())
                    .shouldHavePaidItemCount(1)
                    .shouldHaveProductInCart(String.valueOf(variant.productId()), remaining.productTitle(), 1)
                    .shouldHaveVariantTotal(variant.id(), expectedTotal)
                    .shouldHaveCartTotal(expectedTotal);
        }
    }

    @Test
    @Story("Сохранение корзины")
    @DisplayName("После обновления страницы сохраняются оба товара, их количество и стоимость")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void cartShouldPreserveProductsAfterPageRefresh() {
        List<AvailableVariant> selections = selectTwoProducts();
        String expectedTotal = formatPrice(selections.get(0).variant().price().add(selections.get(1).variant().price()));

        try (CartFixture fixture = new CartFixture(api.cart)) {
            prepareCart(1, selections.get(0), selections.get(1));
            cartPage.openCartPage();
            checkCartProducts(selections);
            cartPage.shouldHaveCartTotal(expectedTotal);

            cartPage.refreshCart();
            checkCartProducts(selections);
            cartPage.shouldHaveCartTotal(expectedTotal);
        }
    }

    private AvailableVariant selectProduct(int minimumQuantity) {
        return step("Подобрать товар с остатком не менее " + minimumQuantity,
                () -> products.findAvailableVariant("all",
                        item -> item.quantity() >= minimumQuantity && item.price().signum() > 0));
    }

    private List<AvailableVariant> selectTwoProducts() {
        return step("Подобрать два разных товара в наличии", () -> {
            var first = selectProduct(1);
            var second = products.findAvailableVariant("all",
                    item -> item.productId() != first.variant().productId() && item.price().signum() > 0);
            return List.of(first, second);
        });
    }

    private void prepareCart(int quantity, AvailableVariant... selections) {
        for (var selection : selections) {
            api.cart.addItem(new AddToCartRequestModel(selection.variant().id(), quantity));
        }
        step("Передать гостевую сессию в браузер", () -> SessionHelper.transferToBrowser(api.cart.cookies));
    }

    private void checkCartProducts(List<AvailableVariant> selections) {
        cartPage.shouldHaveCartOpened("Корзина").shouldHavePaidItemCount(2);
        for (var selection : selections) {
            ProductVariantModel variant = selection.variant();
            cartPage.shouldHaveProductInCart(String.valueOf(variant.productId()), selection.productTitle(), 1)
                    .shouldHaveVariantTotal(variant.id(), formatPrice(variant.price()));
        }
    }

    private static String formatPrice(BigDecimal price) {
        return price.stripTrailingZeros().toPlainString() + " руб";
    }
}
