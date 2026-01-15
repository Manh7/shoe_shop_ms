package com.ducmanh.product_service.entity;

import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class ProductImage {
    private String imageId;
    private String productId;
    private String imageUrl;
    private String publicId;
}
