package ru.sbleskom.api;

import io.qameta.allure.Step;
import io.restassured.filter.Filter;
import io.restassured.filter.cookie.CookieFilter;
import io.restassured.response.Response;
import ru.sbleskom.api.models.cart.AddToCartRequestModel;
import ru.sbleskom.api.models.cart.CartResponseModel;

import java.net.URI;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static ru.sbleskom.api.specs.BaseSpec.BASE_URI;
import static ru.sbleskom.api.specs.cart.CartSpec.SUCCESSFUL_CART_PATCH_RESPONSE;
import static ru.sbleskom.api.specs.cart.CartSpec.SUCCESSFUL_CART_RESPONSE;
import static ru.sbleskom.api.specs.cart.CartSpec.cartMutationRequestSpec;
import static ru.sbleskom.api.specs.cart.CartSpec.cartPatchRequestSpec;
import static ru.sbleskom.api.specs.cart.CartSpec.cartRequestSpec;

public class CartApi {

    private static final String CART_PATH = "/cart_items";
    private static final String FRONT_CART_PATH = "/front_api/cart.json";
    private static final String CSRF_COOKIE = "x_csrf_token";

    private final CookieFilter cookies = new CookieFilter();
    private final String origin;
    private String csrfToken;
    private final Filter captureCsrfToken = (request, responseSpec, context) -> {
        Response response = context.next(request, responseSpec);
        String updatedCsrfToken = response.getCookie(CSRF_COOKIE);
        if (updatedCsrfToken != null) {
            csrfToken = updatedCsrfToken;
        }
        return response;
    };

    public CartApi() {
        URI uri = URI.create(BASE_URI);
        origin = uri.getScheme() + "://" + uri.getRawAuthority();
    }

    @Step("Получение корзины GET /cart_items/v2.json")
    public CartResponseModel getCartV2() {
        return given(cartRequestSpec(cookies))
                .filter(captureCsrfToken)
                .when()
                .get(CART_PATH + "/v2.json")
                .then()
                .spec(SUCCESSFUL_CART_RESPONSE)
                .extract()
                .as(CartResponseModel.class);
    }

    @Step("Добавление товара в корзину PATCH /front_api/cart.json")
    public CartResponseModel addItem(AddToCartRequestModel item) {
        return requestAddItem(item)
                .then()
                .spec(SUCCESSFUL_CART_PATCH_RESPONSE)
                .extract()
                .as(CartResponseModel.class);
    }

    public Response requestAddItem(AddToCartRequestModel item) {
        Map<String, Object> body = Map.of(
                "lang", "",
                "_method", "patch",
                "variant_ids", Map.of(Long.toString(item.variantId()), item.quantity()),
                "accessoriable_variant_ids", Map.of(),
                "order_line_comments", Map.of());

        return given(cartPatchRequestSpec(cookies, origin, origin + "/collection/all"))
                .filter(captureCsrfToken)
                .body(body)
                .when()
                .patch(FRONT_CART_PATH);
    }

    @Step("Удаление товара из корзины DELETE /cart_items/{variantId}.json")
    public CartResponseModel deleteItem(long variantId) {
        return requestDeleteItem(variantId)
                .then()
                .spec(SUCCESSFUL_CART_RESPONSE)
                .extract()
                .as(CartResponseModel.class);
    }

    public Response requestDeleteItem(long variantId) {
        return given(cartMutationRequestSpec(cookies, requireCsrfToken(), origin, origin + CART_PATH))
                .filter(captureCsrfToken)
                .pathParam("variantId", variantId)
                .when()
                .delete(CART_PATH + "/{variantId}.json");
    }

    private String requireCsrfToken() {
        if (csrfToken == null || csrfToken.isBlank()) {
            throw new IllegalStateException("Перед изменением гостевой корзины запросите её содержимое, чтобы получить CSRF-токен");
        }
        return csrfToken;
    }
}
