package com.pricingplatform.db;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Properties;

public class DatabaseConnection {
    private static Connection connection = null;
    private static Driver pgDriver = null;

    private static Driver getDriver() {
        if (pgDriver == null) {
            try {
                pgDriver = new org.postgresql.Driver();
                System.out.println("PostgreSQL JDBC Driver instantiated successfully");
            } catch (Exception e) {
                System.err.println("Failed to instantiate PostgreSQL driver: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return pgDriver;
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = System.getenv("DATABASE_URL");
            if (url == null || url.isEmpty()) {
                throw new SQLException("DATABASE_URL environment variable is not set");
            }
            
            // Fix URL format: Neon provides "postgresql://user:pass@host/db"
            // JDBC needs "jdbc:postgresql://host/db" with user/pass as properties
            Properties props = new Properties();
            
            if (url.startsWith("postgresql://") && !url.startsWith("jdbc:")) {
                // Parse URL to extract username and password
                // Format: postgresql://username:password@host:port/database?params
                String tempUrl = url.substring("postgresql://".length());
                
                // Extract credentials if present
                if (tempUrl.contains("@")) {
                    String credentials = tempUrl.substring(0, tempUrl.indexOf("@"));
                    String remainder = tempUrl.substring(tempUrl.indexOf("@") + 1);
                    
                    if (credentials.contains(":")) {
                        String username = credentials.substring(0, credentials.indexOf(":"));
                        String password = credentials.substring(credentials.indexOf(":") + 1);
                        props.setProperty("user", username);
                        props.setProperty("password", password);
                    }
                    
                    url = "jdbc:postgresql://" + remainder;
                } else {
                    url = "jdbc:" + url;
                }
            }
            
            Driver driver = getDriver();
            if (driver == null) {
                throw new SQLException("PostgreSQL driver could not be loaded");
            }
            
            // Use driver.connect() directly instead of DriverManager
            // This bypasses classloader issues in fat JARs
            connection = driver.connect(url, props);
            
            if (connection == null) {
                throw new SQLException("Driver returned null connection - URL may be invalid: " + url);
            }
        }
        return connection;
    }

    public static void initializeDatabase() {
        try {
            Connection conn = getConnection();
            executeSqlFile(conn, "/schema.sql");
            System.out.println("Database schema initialized successfully");
            executeSqlFile(conn, "/sample_data.sql");
            System.out.println("Sample data loaded successfully");
        } catch (Exception e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void executeSqlFile(Connection conn, String fileName) throws Exception {
        InputStream inputStream = DatabaseConnection.class.getResourceAsStream(fileName);
        if (inputStream == null) {
            throw new Exception("SQL file not found: " + fileName);
        }

        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder sql = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            sql.append(line).append("\n");
        }
        reader.close();

        Statement stmt = conn.createStatement();
        stmt.execute(sql.toString());
        stmt.close();
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
}
