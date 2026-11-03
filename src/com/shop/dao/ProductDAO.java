
package com.shop.dao;

import com.shop.model.Product;
import com.shop.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    // Add product
    public boolean addProduct(Product product) {

        String sql = "INSERT INTO products " +
                "(product_name, category, purchase_price, selling_price, quantity, minimum_stock_level) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return false;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql)) {

                ps.setString(1, product.getProductName());
                ps.setString(2, product.getCategory());
                ps.setBigDecimal(3,
                        java.math.BigDecimal.valueOf(product.getPurchasePrice()));
                ps.setBigDecimal(4,
                        java.math.BigDecimal.valueOf(product.getSellingPrice()));
                ps.setInt(5, product.getQuantity());
                ps.setInt(6, product.getMinimumStockLevel());

                return ps.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error adding product!");
            e.printStackTrace();
            return false;
        }
    }

    // Get all products
    public List<Product> getAllProducts() {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY product_id DESC";

        try (Connection connection = DBConnection.getConnection()) {

            if (connection == null) {
                return products;
            }

            try (PreparedStatement ps = connection.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product product = new Product();

                    product.setProductId(rs.getInt("product_id"));
                    product.setProductName(rs.getString("product_name"));
                    product.setCategory(rs.getString("category"));
                    product.setPurchasePrice(
                            rs.getBigDecimal("purchase_price").doubleValue());
                    product.setSellingPrice(
                            rs.getBigDecimal("selling_price").doubleValue());
                    product.setQuantity(rs.getInt("quantity"));
                    product.setMinimumStockLevel(
                            rs.getInt("minimum_stock_level"));

                    products.add(product);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving products!");
            e.printStackTrace();
        }

        return products;
    }
}
