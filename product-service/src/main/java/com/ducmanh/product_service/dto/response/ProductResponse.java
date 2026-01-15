package com.ducmanh.product_service.dto.response;

import com.ducmanh.product_service.entity.ProductImage;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {
    private String productId;
    private String name;
    private String description;
    private int price;
    private int stockQuantity;
    private String categoryName;
    private String status;
    private List<ProductImage> productImages;
    private float size;
}
