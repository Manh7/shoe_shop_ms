package com.ducmanh.product_service.controller;

import com.ducmanh.product_service.dto.ApiResponse;
import com.ducmanh.product_service.entity.ProductImage;
import com.ducmanh.product_service.service.ProductImageService;
import com.ducmanh.product_service.service.impl.ProductImageServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("images")
@RequiredArgsConstructor
public class ProductImageController {

    private final ProductImageServiceImpl productImageService;

    @PostMapping("/{productId}")
    public ApiResponse<ProductImage> upload(
            @PathVariable String productId,
            @RequestParam MultipartFile file
    ) {
        return ApiResponse.<ProductImage>builder()
                .result(productImageService.uploadImage(productId, file))
                .build();
    }


    @GetMapping("/{productId}")
    public ApiResponse<List<ProductImage>> getImages(@PathVariable String productId) {
        return ApiResponse.<List<ProductImage>>builder()
                .result(productImageService.getImagesByProduct(productId))
                .build();
    }

    @DeleteMapping("{imageId}")
    public ApiResponse<Void> delete(@PathVariable String imageId) {
        productImageService.deleteImage(imageId);
        return ApiResponse.<Void>builder().build();
    }
}
