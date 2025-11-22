package com.pricingplatform.dao;

import com.pricingplatform.db.DatabaseConnection;
import com.pricingplatform.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public Customer getById(int id) throws SQLException {
        String sql = "SELECT * FROM customers WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();

        Customer customer = null;
        if (rs.next()) {
            customer = new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("segment")
            );
        }
        rs.close();
        stmt.close();
        return customer;
    }

    public List<Customer> getAll() throws SQLException {
        String sql = "SELECT * FROM customers ORDER BY id";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        List<Customer> customers = new ArrayList<>();
        while (rs.next()) {
            customers.add(new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("segment")
            ));
        }
        rs.close();
        stmt.close();
        return customers;
    }

    public Customer create(String name, String segment) throws SQLException {
        String sql = "INSERT INTO customers (name, segment) VALUES (?, ?) RETURNING id";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setString(2, segment);
        
        ResultSet rs = stmt.executeQuery();
        Customer customer = null;
        if (rs.next()) {
            customer = new Customer(rs.getInt("id"), name, segment);
        }
        rs.close();
        stmt.close();
        return customer;
    }
}
