package com.ducmanh.product_service.service.impl;

import com.ducmanh.product_service.DAO.ProductDAO;
import com.ducmanh.product_service.dto.ApiResponse;
import com.ducmanh.product_service.dto.request.ProductRequest;
import com.ducmanh.product_service.dto.request.ProductStockRequest;
import com.ducmanh.product_service.dto.response.OrderResponse;
import com.ducmanh.product_service.dto.response.ProductResponse;
import com.ducmanh.product_service.entity.Product;
import com.ducmanh.product_service.httpClient.OrderClient;
import com.ducmanh.product_service.mapper.ProductMapper;
import com.ducmanh.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductDAO productDAO;
    private final ProductMapper productMapper;
    private final OrderClient orderClient;

    @Override
    public ProductResponse create(ProductRequest request) {

        Product product = productMapper.toProduct(request);

        productDAO.save(product);

        return productMapper.toProductResponse(product);
    }

    @Override
    public ProductResponse getById(String productId) {
        Product product = productDAO.findById(productId);
        return productMapper.toProductResponse(product);
    }

    @Override
    public void updateProduct(String productId, ProductRequest request) {
        Product product = productMapper.toProduct(request);

        productDAO.update(productId, product);
    }

    @Override
    public void delete(String productId) {
        productDAO.delete(productId);
    }

    @Override
    public boolean checkStock(ProductStockRequest request) {
        return productDAO.checkStock(request);
    }

    @Override
    public boolean reduceStock(String orderId) {
        ApiResponse<OrderResponse> order = orderClient.getOrderById(orderId);

        ProductStockRequest productStockRequest = ProductStockRequest.builder().orderDetailResponses(order.getResult().getOrderDetails()).build();

        if(checkStock(productStockRequest)){
            return productDAO.reduceStock(productStockRequest);
        }
        return false;
    }

    @Override
    public Page<ProductResponse> getAll(int page, int size) {
        Page<Product> products = productDAO.getAll(page, size);

        List<ProductResponse> productResponses = products.stream()
                .map(productMapper::toProductResponse).toList();

        Pageable pageable = PageRequest.of(page, size);
        return new PageImpl<>(productResponses, pageable, products.getTotalElements());
    }


}
