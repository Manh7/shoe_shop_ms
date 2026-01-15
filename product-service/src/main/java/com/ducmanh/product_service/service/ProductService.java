package com.ducmanh.product_service.service;

import com.ducmanh.product_service.dto.request.ProductRequest;
import com.ducmanh.product_service.dto.request.ProductStockRequest;
import com.ducmanh.product_service.dto.response.ProductResponse;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {
    ProductResponse create(ProductRequest request);
    ProductResponse getById(String productId);
    void updateProduct(String productId, ProductRequest request);
    void delete(String productId);
    boolean checkStock(ProductStockRequest request);
    boolean reduceStock(String orderId);
    Page<ProductResponse> getAll(int page, int size);
}
