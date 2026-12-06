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
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.sbleskom.api.ApiClient;
import ru.sbleskom.api.models.catalog.CollectionResponseModel;
import ru.sbleskom.api.models.catalog.ProductModel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static io.qameta.allure.SeverityLevel.NORMAL;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Epic("SBLESKOM")
@Feature("Каталог")
@Tag("api")
@DisplayName("API каталога")
class CatalogApiTest {
    private final ApiClient api = new ApiClient();

    @ParameterizedTest(name = "Коллекция «{0}»")
    @ValueSource(strings = {"all", "novinki-2"})
    @Story("Получение товаров из каталога")
    @DisplayName("GET возвращает товары коллекции с названиями и ценами")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void collectionShouldContainProducts(String collectionHandle) {
        CollectionResponseModel collection = step("Запросить коллекцию «" + collectionHandle + "»",
                () -> api.catalog.getCollection(collectionHandle));

        step("Проверить, что коллекция содержит товары", () -> {
            assertTrue(!collection.products().isEmpty(),
                    "Коллекция «" + collectionHandle + "» должна содержать товары");
            assertTrue(collection.count() >= collection.products().size(),
                    "Общее число товаров в коллекции меньше числа товаров в ответе API");
        });

        step("Проверить название, минимальную и максимальную цену каждого товара", () -> {
            List<Executable> productChecks = new ArrayList<>();
            for (ProductModel product : collection.products()) {
                productChecks.add(() -> assertTrue(product.title() != null && !product.title().isBlank(),
                        () -> "У товара с ID " + product.id() + " должно быть название"));
                productChecks.add(() -> assertNotNull(product.priceMin(),
                        () -> "У товара с ID " + product.id() + " должна быть минимальная цена (price_min)"));
                productChecks.add(() -> assertNotNull(product.priceMax(),
                        () -> "У товара с ID " + product.id() + " должна быть максимальная цена (price_max)"));
            }

            assertAll("Название и цены товаров", productChecks);
        });
    }

    @ParameterizedTest(name = "Коллекция «{0}»")
    @ValueSource(strings = {"all", "novinki-2"})
    @Story("Получение товаров из каталога")
    @DisplayName("GET возвращает товары с положительными и уникальными ID")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void collectionProductsShouldHavePositiveAndUniqueIds(String collectionHandle) {
        CollectionResponseModel collection = step("Запросить коллекцию «" + collectionHandle + "»",
                () -> api.catalog.getCollection(collectionHandle));

        step("Проверить, что ID товаров положительные и уникальные в ответе API", () -> {
            Set<Long> productIds = new HashSet<>();
            List<String> errors = new ArrayList<>();
            for (ProductModel product : collection.products()) {
                long productId = product.id();
                if (productId <= 0) {
                    errors.add("ID товара должен быть положительным: " + productId);
                }
                if (!productIds.add(productId)) {
                    errors.add("ID товара повторяется в ответе API: " + productId);
                }
            }

            assertTrue(errors.isEmpty(), () -> String.join("\n", errors));
        });
    }

    @Test
    @Story("Получение товаров из каталога")
    @DisplayName("GET возвращает 404 для несуществующей коллекции")
    @Owner("d.svezhov")
    @Severity(NORMAL)
    void unknownCollectionShouldReturnNotFound() {
        String collectionHandle = "qa-missing-collection";
        Response response = step("Запросить несуществующую коллекцию «" + collectionHandle + "»",
                () -> api.catalog.requestCollection(collectionHandle));

        step("Проверить, что API вернуло HTTP 404", () ->
                assertEquals(404, response.statusCode(), "Код ответа для несуществующей коллекции"));
    }
}
