package com.ducmanh.product_service.entity;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
public class Brand {
    private String brandId;
    private String name;
    private String description;
    private List<Product> products;
}
