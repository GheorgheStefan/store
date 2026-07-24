package com.air.practice.dto.products;

import com.air.practice.dto.ProductCategory;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        ProductCategory category
) {
}
