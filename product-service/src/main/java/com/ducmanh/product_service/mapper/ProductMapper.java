package com.ducmanh.product_service.mapper;

import com.ducmanh.product_service.DAO.CategoryDAO;
import com.ducmanh.product_service.constant.ProductStatus;
import com.ducmanh.product_service.dto.request.ProductRequest;
import com.ducmanh.product_service.dto.response.ProductResponse;
import com.ducmanh.product_service.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class ProductMapper implements RowMapper<Product> {
    private final CategoryDAO categoryDAO;

    public Product toProduct(ProductRequest request){
        return Product.builder()
                .productId(UUID.randomUUID().toString())
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .originalPrice(request.getOriginalPrice())
                .stockQuantity(request.getStockQuantity())
                .categoryId(request.getCategoryId())
                .size(request.getSize())
                .status(ProductStatus.CREATE)
                .build();
    }

    public ProductResponse toProductResponse(Product product){
        return ProductResponse.builder()
                .productId(product.getProductId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .status(product.getStatus())
                .categoryName(categoryDAO.getById(product.getCategoryId()).getName())
                .productImages(product.getProductImages())
                .size(product.getSize())
                .build();
    }

    @Override
    public Product mapRow(ResultSet rs, int rowNum) throws SQLException {
        return null;
    }
}
