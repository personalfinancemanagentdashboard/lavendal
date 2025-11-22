package com.pricingplatform.dao;

import com.pricingplatform.db.DatabaseConnection;
import com.pricingplatform.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public Product getById(int id) throws SQLException {
        String sql = "SELECT * FROM products WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();

        Product product = null;
        if (rs.next()) {
            product = new Product(
                rs.getInt("id"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getBigDecimal("base_price")
            );
        }
        rs.close();
        stmt.close();
        return product;
    }

    public List<Product> getAll() throws SQLException {
        String sql = "SELECT * FROM products ORDER BY id";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        List<Product> products = new ArrayList<>();
        while (rs.next()) {
            products.add(new Product(
                rs.getInt("id"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getBigDecimal("base_price")
            ));
        }
        rs.close();
        stmt.close();
        return products;
    }

    public Product create(String sku, String name, BigDecimal basePrice) throws SQLException {
        String sql = "INSERT INTO products (sku, name, base_price) VALUES (?, ?, ?) RETURNING id";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, sku);
        stmt.setString(2, name);
        stmt.setBigDecimal(3, basePrice);
        
        ResultSet rs = stmt.executeQuery();
        Product product = null;
        if (rs.next()) {
            product = new Product(rs.getInt("id"), sku, name, basePrice);
        }
        rs.close();
        stmt.close();
        return product;
    }
}
