package com.jay.market.query;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductQuery {
    private String keyword;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Integer sellerId;
}