package com.ducmanh.product_service.entity;

import lombok.*;

import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode
public class Product {
    private String productId;
    private String name;
    private String description;
    private String status;
    private int price;
    private int originalPrice;
    private int stockQuantity;
    private String categoryId;
    private List<ProductImage> productImages;
    private float size;
}
