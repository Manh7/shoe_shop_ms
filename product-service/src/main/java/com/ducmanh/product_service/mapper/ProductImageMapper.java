package com.ducmanh.product_service.mapper;

import com.ducmanh.product_service.dto.request.ProductImageRequest;
import com.ducmanh.product_service.entity.ProductImage;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProductImageMapper {
    public ProductImage toProductImage(ProductImageRequest productImageRequest){
        return ProductImage.builder()
                .imageId(UUID.randomUUID().toString())
                .productId(productImageRequest.getProductId())
                .imageUrl(productImageRequest.getImageUrl())
                .build();
    }
}
