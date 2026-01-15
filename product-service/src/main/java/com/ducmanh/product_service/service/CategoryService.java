package com.ducmanh.product_service.service;

import com.ducmanh.product_service.dto.request.CategoryRequest;
import com.ducmanh.product_service.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse createBrand(CategoryRequest categoryRequest);
    List<CategoryResponse> getAll();
    CategoryResponse getById(String id);
    CategoryResponse updateBrand(String categoryId,CategoryRequest categoryRequest);
    void delete(String id);
}
