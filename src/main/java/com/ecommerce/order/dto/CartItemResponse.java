package com.ecommerce.order.dto;

import com.ecommerce.product.dto.ProductResponse;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemResponse {

    private Long productId;
    private ProductResponse product;
    private Integer quantity;
    private BigDecimal price;
}