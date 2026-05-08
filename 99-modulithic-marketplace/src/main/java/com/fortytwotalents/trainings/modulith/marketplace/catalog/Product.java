package com.fortytwotalents.trainings.modulith.marketplace.catalog;

import java.math.BigDecimal;

public record Product(String code, String name, String description, String imageUrl, BigDecimal price) {
}
