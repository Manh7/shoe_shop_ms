package com.ducmanh.product_service.DAO;

import com.ducmanh.product_service.dto.request.ProductStockRequest;
import com.ducmanh.product_service.entity.Product;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductDAO {
    void save(Product product);
    Page<Product> getAll(int page , int size);
    Long getTotalProduct();
    Product findById(String productId);
    void update(String product_id , Product product);
    void delete(String productId);
//    void addProductMaterial(String productId, String name);
//    List<ProductResponse> searchProducts(int page , int size,String name, Double minPrice, Double maxPrice,
//                                         String materialName, String categoryName , String brandName);
    boolean checkStock(ProductStockRequest stockRequest);
    boolean reduceStock(ProductStockRequest stockRequest);
//    List<Product> getAllProducts();
//    List<String> findProductRelatedByBrandId(String productId);
}
