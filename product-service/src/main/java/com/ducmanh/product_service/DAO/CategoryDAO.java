package com.ducmanh.product_service.DAO;

import com.ducmanh.product_service.entity.Category;

import java.util.List;

public interface CategoryDAO {
    void save(Category category);
    List<Category> getAll();
    Category getById(String categoryId);
    void update(String categoryId, Category category);
    void delete(String categoryId);
}
