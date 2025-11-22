package com.pricingplatform.dao;

import com.pricingplatform.db.DatabaseConnection;
import com.pricingplatform.model.PricingRule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PricingRuleDAO {

    public List<PricingRule> getActiveRules() throws SQLException {
        String sql = "SELECT * FROM pricing_rules WHERE active = true ORDER BY priority ASC";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        List<PricingRule> rules = new ArrayList<>();
        while (rs.next()) {
            rules.add(new PricingRule(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("groovy_code"),
                rs.getInt("priority"),
                rs.getBoolean("active")
            ));
        }
        rs.close();
        stmt.close();
        return rules;
    }

    public List<PricingRule> getAll() throws SQLException {
        String sql = "SELECT * FROM pricing_rules ORDER BY priority ASC";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        List<PricingRule> rules = new ArrayList<>();
        while (rs.next()) {
            rules.add(new PricingRule(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("groovy_code"),
                rs.getInt("priority"),
                rs.getBoolean("active")
            ));
        }
        rs.close();
        stmt.close();
        return rules;
    }

    public PricingRule create(String name, String description, String groovyCode, int priority) throws SQLException {
        String sql = "INSERT INTO pricing_rules (name, description, groovy_code, priority, active) VALUES (?, ?, ?, ?, true) RETURNING id";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, name);
        stmt.setString(2, description);
        stmt.setString(3, groovyCode);
        stmt.setInt(4, priority);
        
        ResultSet rs = stmt.executeQuery();
        PricingRule rule = null;
        if (rs.next()) {
            rule = new PricingRule(rs.getInt("id"), name, description, groovyCode, priority, true);
        }
        rs.close();
        stmt.close();
        return rule;
    }
}
