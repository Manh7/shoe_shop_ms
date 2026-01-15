package com.ducmanh.product_service.service.impl;

import com.ducmanh.product_service.DAO.ProductImageDAO;
import com.ducmanh.product_service.dto.request.ProductImageRequest;
import com.ducmanh.product_service.entity.ProductImage;
import com.ducmanh.product_service.mapper.ProductImageMapper;
import com.ducmanh.product_service.service.ProductImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductImageServiceImpl {

    private final ProductImageDAO productImageDao;
    private final CloudinaryService cloudinaryService;


    public ProductImage uploadImage(String productId, MultipartFile file) {

        var upload = cloudinaryService.uploadProductImage(file, "products/" + productId);

        ProductImage image = new ProductImage();
        image.setImageId(UUID.randomUUID().toString());
        image.setProductId(productId);
        image.setImageUrl(upload.secureUrl());
        image.setPublicId(upload.publicId());

        productImageDao.save(image);
        return image;
    }

    public List<ProductImage> getImagesByProduct(String productId) {
        return productImageDao.findByProductId(productId);
    }

    public void deleteImage(String imageId) {
        ProductImage image = productImageDao.findById(imageId)
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));

        // xoá cloudinary trước
        cloudinaryService.deleteByPublicId(image.getPublicId());

        // xoá DB
        productImageDao.deleteById(imageId);
    }
}


