package com.ducmanh.product_service.dto.request;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImageRequest {
    private String productId;
    private String imageUrl;
}
