package com.banking.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database utility class - manages database connections
 * Loads database configuration and provides connections
 */
public class DatabaseUtil {
    private static Properties properties = new Properties();
    private static boolean initialized = false;
    
    // Load database properties from application.properties file
    static {
        try (InputStream input = DatabaseUtil.class.getClassLoader()
                .getResourceAsStream("application.properties")) {
            
            if (input == null) {
                throw new IOException("application.properties not found in resources folder!");
            }

            properties.load(input);
            initialized = true;

            // Load MySQL JDBC driver
            Class.forName(properties.getProperty("db.driver"));
            System.out.println("✅ Database driver loaded successfully.");
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("❌ Error loading database configuration: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            throw new SQLException("Database configuration not initialized");
        }
        
        String url = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");
        
        return DriverManager.getConnection(url, username, password);
    }
    
    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("❌ Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get database URL from properties
     * @return database URL
     */
    public static String getDatabaseUrl() {
        return properties.getProperty("db.url", "jdbc:mysql://localhost:3306/banking_system");
    }
    
    /**
     * Close connection safely
     * @param connection Connection to close
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("⚠️ Error closing connection: " + e.getMessage());
            }
        }
    }
}
