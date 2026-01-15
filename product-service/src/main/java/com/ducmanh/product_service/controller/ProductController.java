package com.ducmanh.product_service.controller;


import com.ducmanh.product_service.dto.ApiResponse;
import com.ducmanh.product_service.dto.request.ProductRequest;
import com.ducmanh.product_service.dto.request.ProductStockRequest;
import com.ducmanh.product_service.dto.response.ProductResponse;
import com.ducmanh.product_service.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping
    public ApiResponse<ProductResponse> createProduct(@RequestBody ProductRequest request){
        ProductResponse response = productService.create(request);
        return ApiResponse.<ProductResponse>builder()
                .result(response)
                .build();
    }

    @GetMapping("/{productId}")
    public ApiResponse<ProductResponse> getProductById(@PathVariable String productId) {
        return ApiResponse.<ProductResponse>builder()
                .result(productService.getById(productId))
                .build();
    }

    @GetMapping("/public/getAll")
    public ApiResponse<Page<ProductResponse>> getAll(@RequestParam(value = "page", defaultValue = "0") int page,
                                                     @RequestParam(value = "size", defaultValue = "10") int size) {
        return ApiResponse.<Page<ProductResponse>>builder()
                .result(productService.getAll(page,size))
                .build();
    }

    @PutMapping("/{productId}")
    public ApiResponse<Void> updateProduct(@PathVariable String productId, @RequestBody ProductRequest productRequest) {
        productService.updateProduct(productId,productRequest);
        return ApiResponse.<Void>builder().build();
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Void> deleteProduct(@PathVariable String productId) {
        productService.delete(productId);
        return ApiResponse.<Void>builder().build();
    }

    @PostMapping("/check-stock")
    public ApiResponse<Boolean> checkProductStock(@RequestBody ProductStockRequest stockRequest) {
        return ApiResponse.<Boolean>builder().result(productService.checkStock(stockRequest)).build();
    }

    @PutMapping("/reduce-stock/{orderId}")
    public ApiResponse<Boolean> reduceProductStock(@PathVariable String orderId) {
        return ApiResponse.<Boolean>builder().result(productService.reduceStock(orderId)).build();
    }


}
