package com.ducmanh.product_service.DAO.impl;

import com.ducmanh.product_service.DAO.ProductDAO;
import com.ducmanh.product_service.DAO.ProductImageDAO;
import com.ducmanh.product_service.constant.ProductStatus;
import com.ducmanh.product_service.dto.request.ProductStockRequest;
import com.ducmanh.product_service.dto.response.OrderDetailResponse;
import com.ducmanh.product_service.entity.Product;
import com.ducmanh.product_service.exception.AppException;
import com.ducmanh.product_service.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ProductDaoImpl implements ProductDAO {

    private final DataSource dataSource;
    private final ProductImageDAO productImageDAO;

    @Override
    public void save(Product product) {
        String sql = "INSERT INTO product (product_id, name, description, price, original_price, stock_quantity, category_id, size, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, product.getProductId());
            stmt.setString(2, product.getName());
            stmt.setString(3, product.getDescription());
            stmt.setInt(4, product.getPrice());
            stmt.setInt(5, product.getOriginalPrice());
            stmt.setInt(6, product.getStockQuantity());
            stmt.setString(7, product.getCategoryId());
            stmt.setFloat(8, product.getSize());
            stmt.setString(9,product.getStatus());

            stmt.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    @Override
    public Page<Product> getAll(int page, int size) {
        List<Product> products = new ArrayList<>();
        Pageable pageable = PageRequest.of(page, size);
        int pageSize = pageable.getPageSize();
        int offset = pageable.getPageNumber() * pageSize;
        String sql = "SELECT * FROM product LIMIT " + pageSize + " OFFSET " + offset;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            try(ResultSet resultSet = preparedStatement.executeQuery(sql)){
                while (resultSet.next()) {
                    Product product = Product.builder()
                            .productId(resultSet.getString("product_id"))
                            .name(resultSet.getString("name"))
                            .description(resultSet.getString("description"))
                            .price(resultSet.getInt("price"))
                            .originalPrice(resultSet.getInt("original_price"))
                            .stockQuantity(resultSet.getInt("stock_quantity"))
                            .categoryId(resultSet.getString("category_id"))
                            .status(resultSet.getString("status"))
                            .size(resultSet.getFloat("size"))
                            .build();

                    product.setProductImages(productImageDAO.findByProductId(resultSet.getString("product_id")));
                    products.add(product);
                }
            }
            // Câu truy vấn đếm tổng số sản phẩm
            return new PageImpl<>(products, pageable, getTotalProduct());

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching products", e);
        }
    }

    @Override
    public Long getTotalProduct(){
        String sql = "SELECT COUNT(*) FROM product";
        Long total = 0L;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            try( ResultSet resultSet = preparedStatement.executeQuery(sql)) {
                if (resultSet.next()) {
                    total = resultSet.getLong(1);
                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return total;
    }

    @Override
    public Product findById(String productId) {
        String sql = "SELECT * FROM product WHERE product_id = ?";
        Product product = new Product();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, productId);

            try (ResultSet resultSet = stmt.executeQuery()) {
                if (resultSet.next()) {
                    product = Product.builder()
                            .productId(resultSet.getString("product_id"))
                            .name(resultSet.getString("name"))
                            .description(resultSet.getString("description"))
                            .price(resultSet.getInt("price"))
                            .originalPrice(resultSet.getInt("original_price"))
                            .stockQuantity(resultSet.getInt("stock_quantity"))
                            .categoryId(resultSet.getString("category_id"))
                            .status(resultSet.getString("status"))
                            .size(resultSet.getFloat("size"))
                            .build();

                    product.setProductImages(productImageDAO.findByProductId(productId));

                }
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return product;
    }

    @Override
    public void update(String product_id, Product product) {
        String sql = "UPDATE product SET name = ?, description = ?, price = ?, original_price = ?, stock_quantity = ?, category_id = ?, size = ? , status = ?" +
                "WHERE product_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setInt(3, product.getPrice());
            stmt.setInt(4, product.getOriginalPrice());
            stmt.setInt(5, product.getStockQuantity());
            stmt.setString(6, product.getCategoryId());
            stmt.setFloat(7, product.getSize());
            stmt.setString(8, product.getStatus());
            stmt.setString(9, product_id);

            stmt.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    @Override
    public void delete(String productId) {
        String sql = "DELETE FROM product WHERE product_id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, productId);
            stmt.executeUpdate();
        }catch (SQLException e){
            e.printStackTrace();
        }
    }

    @Override
    public boolean checkStock(ProductStockRequest stockRequest) {

        for (OrderDetailResponse orderDetail : stockRequest.getOrderDetailResponses()) {

            String sql = "SELECT stock_quantity FROM product WHERE product_id = ?";

            try (Connection connection = dataSource.getConnection();
                 PreparedStatement stmt = connection.prepareStatement(sql)) {

                stmt.setString(1, orderDetail.getProductId());

                try (ResultSet resultSet = stmt.executeQuery()) {

                    if (!resultSet.next()) {
                        throw new AppException(ErrorCode.PRODUCT_NOT_FOUND);
                    }

                    int stock = resultSet.getInt("stock_quantity");

                    if (stock < orderDetail.getQuantity()) {
                        updateProductStatus(ProductStatus.OUT_OF_STOCK);
                        throw new AppException(ErrorCode.OUT_OF_STOCK);
                    }
                }

            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }

        // ✅ Chỉ chạy đến đây khi TẤT CẢ đều đủ hàng
        return true;
    }

    @Override
    public boolean reduceStock(ProductStockRequest stockRequest) {
        String sql = "UPDATE product " +
                "SET stock_quantity = stock_quantity - ? " +
                "WHERE product_id = ?";

        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);

            try (PreparedStatement stmt = connection.prepareStatement(sql)) {

                for (OrderDetailResponse d : stockRequest.getOrderDetailResponses()) {
                    stmt.setInt(1, d.getQuantity());
                    stmt.setString(2, d.getProductId());

                    int updated = stmt.executeUpdate();
                    if (updated == 0) {
                        connection.rollback();
                        updateProductStatus(ProductStatus.ERROR);
                        return false;
                    }
                }

                connection.commit();
                updateProductStatus(ProductStatus.SUCCESS);
                return true;

            } catch (SQLException e) {
                connection.rollback();
                updateProductStatus(ProductStatus.ERROR);
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public void updateProductStatus(String productStatus){
        String sql = "UPDATE product SET status = ?";
        try(Connection connection = dataSource.getConnection();
            PreparedStatement stmt = connection.prepareStatement(sql)){
            stmt.setString(1,productStatus);
            stmt.executeUpdate();

        }catch (SQLException e){
            e.printStackTrace();
        }
    }
}
