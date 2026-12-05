package ru.sbleskom.api.models.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ProductModel(
        long id,
        String title,
        @JsonProperty("price_min") BigDecimal priceMin,
        @JsonProperty("price_max") BigDecimal priceMax,
        boolean available,
        List<ProductVariantModel> variants
) {}
