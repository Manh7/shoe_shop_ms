package com.ducmanh.product_service.dto.response;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UploadImageResponse {
    private String imageId;
    private String productId;
    private String imageUrl;
    private String publicId;
}
