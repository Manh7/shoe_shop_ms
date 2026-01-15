package com.ducmanh.product_service.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {
    private String name;
    private String description;
    private int price;
    private int originalPrice;
    private int stockQuantity;
    private String categoryId;
    private float size;
}
