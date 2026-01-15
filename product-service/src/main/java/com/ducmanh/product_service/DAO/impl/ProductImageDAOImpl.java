package com.ducmanh.product_service.DAO.impl;

import com.ducmanh.product_service.DAO.ProductImageDAO;
import com.ducmanh.product_service.dto.request.ProductImageRequest;
import com.ducmanh.product_service.entity.ProductImage;
import com.ducmanh.product_service.mapper.ProductImageMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ProductImageDAOImpl implements ProductImageDAO {
    private final DataSource dataSource;
    private final ProductImageMapper productImageMapper;

    @Override
    public void save(ProductImage image) {
        String sql = """
            INSERT INTO product_image (image_id, product_id, image_url, public_id)
            VALUES (?, ?, ?, ?)
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, image.getImageId());
            ps.setString(2, image.getProductId());
            ps.setString(3, image.getImageUrl());
            ps.setString(4, image.getPublicId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to insert product image", e);
        }
    }


    // ================= SELECT BY ID =================
    @Override
    public Optional<ProductImage> findById(String imageId) {
        String sql = """
            SELECT image_id, product_id, image_url, public_id
            FROM product_image
            WHERE image_id = ?
        """;

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find product image by id", e);
        }
    }

    // ================= SELECT BY PRODUCT =================
    @Override
    public List<ProductImage> findByProductId(String productId) {
        String sql = """
            SELECT image_id, product_id, image_url, public_id
            FROM product_image
            WHERE product_id = ?
        """;

        List<ProductImage> images = new ArrayList<>();

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    images.add(mapRow(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find images by productId", e);
        }

        return images;
    }

    // ================= DELETE =================
    @Override
    public void deleteById(String imageId) {
        String sql = "DELETE FROM product_image WHERE image_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, imageId);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete product image", e);
        }
    }

    // ================= ROW MAPPER =================
    private ProductImage mapRow(ResultSet rs) throws SQLException {
        ProductImage image = new ProductImage();
        image.setImageId(rs.getString("image_id"));
        image.setProductId(rs.getString("product_id"));
        image.setImageUrl(rs.getString("image_url"));
        image.setPublicId(rs.getString("public_id"));
        return image;
    }
}
