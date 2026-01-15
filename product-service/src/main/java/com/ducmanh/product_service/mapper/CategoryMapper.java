package com.ducmanh.product_service.mapper;

import com.ducmanh.product_service.dto.request.CategoryRequest;
import com.ducmanh.product_service.dto.response.CategoryResponse;
import com.ducmanh.product_service.entity.Category;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CategoryMapper {

    public Category toCategory(CategoryRequest categoryRequest){
        return Category.builder()
                .categoryId(UUID.randomUUID().toString())
                .name(categoryRequest.getName())
                .description(categoryRequest.getDescription())
                .build();
    }
    public CategoryResponse toCategoryResponse(Category category){
        return CategoryResponse.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
