package com.ducmanh.product_service.service.impl;

import com.ducmanh.product_service.DAO.CategoryDAO;
import com.ducmanh.product_service.dto.request.CategoryRequest;
import com.ducmanh.product_service.dto.response.CategoryResponse;
import com.ducmanh.product_service.entity.Category;
import com.ducmanh.product_service.mapper.CategoryMapper;
import com.ducmanh.product_service.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDAO categoryDAO;
    private final CategoryMapper categoryMapper;


    @Override
    public CategoryResponse createBrand(CategoryRequest categoryRequest) {
        Category category = categoryMapper.toCategory(categoryRequest);
        categoryDAO.save(category);
        return categoryMapper.toCategoryResponse(category);
    }

    @Override
    public List<CategoryResponse> getAll() {
        List<Category> categories = categoryDAO.getAll();
        return categories.stream().map(categoryMapper::toCategoryResponse).toList();
    }

    @Override
    public CategoryResponse getById(String id) {
        Category category = categoryDAO.getById(id);
        return categoryMapper.toCategoryResponse(category);
    }

    @Override
    public CategoryResponse updateBrand(String categoryId, CategoryRequest categoryRequest) {
        Category category = categoryMapper.toCategory(categoryRequest);
        categoryDAO.update(categoryId,category);
        return categoryMapper.toCategoryResponse(category);
    }

    @Override
    public void delete(String id) {
        categoryDAO.delete(id);
    }
}
