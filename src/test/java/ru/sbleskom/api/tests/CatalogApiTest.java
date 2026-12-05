package ru.sbleskom.api.tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.Story;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ru.sbleskom.api.ApiClient;
import ru.sbleskom.api.models.catalog.CollectionResponseModel;
import ru.sbleskom.api.models.catalog.ProductModel;

import static io.qameta.allure.Allure.step;
import static io.qameta.allure.SeverityLevel.CRITICAL;
import static org.junit.jupiter.api.Assertions.assertAll;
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
    @DisplayName("GET возвращает товары коллекции")
    @Owner("d.svezhov")
    @Severity(CRITICAL)
    void collectionShouldContainProducts(String collectionHandle) {
        CollectionResponseModel collection = step("Запросить коллекцию «" + collectionHandle + "»",
                () -> api.catalog.getCollection(collectionHandle));

        step("Проверить общее число товаров, ID и название первого товара", () -> {
            assertTrue(!collection.products().isEmpty(),
                    "Коллекция «" + collectionHandle + "» должна содержать товары");
            ProductModel firstProduct = collection.products().get(0);
            assertAll(
                    () -> assertTrue(collection.count() >= collection.products().size(),
                            "Общее число товаров в коллекции меньше числа товаров в ответе API"),
                    () -> assertTrue(firstProduct.id() > 0, "У товара должен быть положительный ID"),
                    () -> assertTrue(!firstProduct.title().isBlank(),
                            "У товара должно быть название")
            );
        });
    }
}
