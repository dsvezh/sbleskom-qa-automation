package ru.sbleskom.web.pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.exactOwnText;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.match;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.url;

public class CartPage {
    private final SelenideElement cartHeading = $(".checkout__main-title");
    private final ElementsCollection cartItems = $$(".cart-item[data-item-id]");
    private final String itemTitle = ".item-title";
    private final String itemQuantity = ".product-qtt__qtt";
    private final String itemTotal = "[data-cart-item-total-price]";
    private final ElementsCollection paidItems = cartItems.filterBy(match("положительная сумма позиции",
            item -> $(item).$(itemTotal).getText().matches("[1-9][0-9]* руб")));

    @Step("Открыть корзину")
    public CartPage openCartPage() {
        open("/cart_items");
        return this;
    }

    @Step("Проверить открытие корзины с заголовком: {expectedHeading}")
    public CartPage shouldHaveCartOpened(String expectedHeading) {
        webdriver().shouldHave(url(Configuration.baseUrl + "/cart_items"));
        cartHeading.shouldBe(visible).shouldHave(exactText(expectedHeading));
        return this;
    }

    @Step("Проверить число платных позиций в корзине: {expectedCount}")
    public CartPage shouldHavePaidItemCount(int expectedCount) {
        paidItems.shouldHave(size(expectedCount));
        return this;
    }

    @Step("Проверить товар в корзине: {expectedTitle}, количество {expectedQuantity}")
    public CartPage shouldHaveProductInCart(String expectedProductId, String expectedTitle, int expectedQuantity) {
        SelenideElement cartItem = paidItems.findBy(attribute("data-product-id", expectedProductId));
        cartItem.shouldBe(visible);
        cartItem.$(itemTitle).shouldBe(visible).shouldHave(exactOwnText(expectedTitle));
        cartItem.$(itemQuantity).shouldBe(visible).shouldHave(value(String.valueOf(expectedQuantity)));
        return this;
    }

    @Step("Проверить сумму позиции для варианта {variantId}: {expectedTotal}")
    public CartPage shouldHaveVariantTotal(long variantId, String expectedTotal) {
        cartItems.findBy(attribute("data-item-id", String.valueOf(variantId)))
                .shouldBe(visible)
                .$(itemTotal).shouldBe(visible).shouldHave(exactText(expectedTotal));
        return this;
    }
}
