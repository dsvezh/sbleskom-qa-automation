package ru.sbleskom.web.pages;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.exactOwnText;
import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.matchText;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.refresh;
import static com.codeborne.selenide.Selenide.webdriver;
import static com.codeborne.selenide.WebDriverConditions.url;

public class CartPage {
    private final SelenideElement cartHeading = $(".checkout__main-title");
    private final String itemSelector = ".cart-item[data-item-id]";
    private final ElementsCollection cartItems = $$(itemSelector);
    private final String itemTitle = ".item-title";
    private final String itemQuantity = ".product-qtt__qtt";
    private final String increaseButton = "[data-quantity-change='1']";
    private final String decreaseButton = "[data-quantity-change='-1']";
    private final String deleteButton = "[data-item-delete]";
    private final SelenideElement emptyMessage = $(".js-cart-empty");
    private final SelenideElement cartTotal = $("[data-cart-total-price]");
    private final String itemTotal = "[data-cart-item-total-price]";
    private final ElementsCollection paidItemTotals = $$(itemSelector + " " + itemTotal)
            .filterBy(matchText("^[1-9][0-9]* руб$"));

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
        paidItemTotals.shouldHave(size(expectedCount));
        return this;
    }

    @Step("Проверить товар в корзине: {expectedTitle}, количество {expectedQuantity}")
    public CartPage shouldHaveProductInCart(String expectedProductId, String expectedTitle, int expectedQuantity) {
        SelenideElement cartItem = cartItems.findBy(attribute("data-product-id", expectedProductId));
        cartItem.shouldBe(visible);
        cartItem.$(itemTitle).shouldBe(visible).shouldHave(exactOwnText(expectedTitle));
        cartItem.$(itemQuantity).shouldBe(visible).shouldHave(value(String.valueOf(expectedQuantity)));
        return this;
    }

    private SelenideElement variantItem(long variantId) {
        return cartItems.findBy(attribute("data-item-id", String.valueOf(variantId)));
    }

    @Step("Увеличить количество варианта {variantId} на одну единицу")
    public CartPage increaseQuantity(long variantId) {
        variantItem(variantId).$(increaseButton).click();
        return this;
    }

    @Step("Уменьшить количество варианта {variantId} на одну единицу")
    public CartPage decreaseQuantity(long variantId) {
        variantItem(variantId).$(decreaseButton).click();
        return this;
    }

    @Step("Удалить вариант {variantId} из корзины")
    public CartPage removeVariant(long variantId) {
        variantItem(variantId).$(deleteButton).click();
        return this;
    }

    @Step("Проверить отсутствие варианта {variantId} в корзине")
    public CartPage shouldNotHaveVariant(long variantId) {
        cartItems.filterBy(attribute("data-item-id", String.valueOf(variantId))).shouldHave(size(0));
        return this;
    }

    @Step("Проверить отсутствие позиций и сообщение о пустой корзине")
    public CartPage shouldBeEmpty(String expectedMessage) {
        emptyMessage.shouldBe(visible).shouldHave(exactText(expectedMessage));
        cartItems.shouldHave(size(0));
        return this;
    }

    @Step("Обновить страницу корзины")
    public CartPage refreshCart() {
        refresh();
        return this;
    }

    @Step("Проверить количество варианта {variantId}: {expectedQuantity}")
    public CartPage shouldHaveVariantQuantity(long variantId, int expectedQuantity) {
        variantItem(variantId).$(itemQuantity).shouldBe(visible).shouldHave(value(String.valueOf(expectedQuantity)));
        return this;
    }

    @Step("Проверить сумму позиции для варианта {variantId}: {expectedTotal}")
    public CartPage shouldHaveVariantTotal(long variantId, String expectedTotal) {
        variantItem(variantId).shouldBe(visible).$(itemTotal).shouldBe(visible).shouldHave(exactText(expectedTotal));
        return this;
    }

    @Step("Проверить итоговую стоимость корзины: {expectedTotal}")
    public CartPage shouldHaveCartTotal(String expectedTotal) {
        cartTotal.shouldBe(visible).shouldHave(exactText(expectedTotal));
        return this;
    }
}
