package com.ducmanh.product_service.DAO;

import com.ducmanh.product_service.dto.request.ProductImageRequest;
import com.ducmanh.product_service.entity.ProductImage;

import java.util.List;
import java.util.Optional;

public interface ProductImageDAO {
    void save(ProductImage image);

    Optional<ProductImage> findById(String imageId);

    List<ProductImage> findByProductId(String productId);

    void deleteById(String imageId);
}
