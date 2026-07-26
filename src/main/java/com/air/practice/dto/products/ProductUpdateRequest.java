package com.air.practice.dto.products;

import com.air.practice.dto.ProductCategory;

import java.math.BigDecimal;

public record ProductUpdateRequest(
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        ProductCategory category
) {

}
