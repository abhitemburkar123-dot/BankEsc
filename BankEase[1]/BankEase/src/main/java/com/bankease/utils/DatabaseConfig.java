package com.bankease.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database configuration utility class
 */
public class DatabaseConfig {
    private static final String CLASSPATH_CONFIG = "/config/database.properties";
    private static final String EXTERNAL_CONFIG_FILE = "config/database.properties";
    
    private static String url;
    private static String username;
    private static String password;
    private static String driver;
    
    static {
        loadDatabaseConfig();
    }
    
    /**
     * Load database configuration from properties file
     */
    private static void loadDatabaseConfig() {
        Properties props = new Properties();

        try {
            // 1) Try to load from classpath (packaged in the JAR)
            try (var is = DatabaseConfig.class.getResourceAsStream(CLASSPATH_CONFIG)) {
                if (is != null) {
                    props.load(is);
                }
            } catch (IOException ignored) {
                // Move on to external file if classpath load fails
            }

            // 2) If not loaded yet, try external file (useful for overrides)
            if (props.isEmpty()) {
                try (FileInputStream fis = new FileInputStream(EXTERNAL_CONFIG_FILE)) {
                    props.load(fis);
                } catch (IOException e) {
                    System.out.println("Database config not found on classpath or external path, using XAMPP defaults.");
                    setDefaultConfig();
                    applyEnvOverrides();
                    return;
                }
            }

            url = props.getProperty("db.url");
            username = props.getProperty("db.username");
            password = props.getProperty("db.password");
            driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");

            // 3) Allow environment variables to override properties
            applyEnvOverrides();

            // 4) Fallback to safe defaults if any are missing
            if (url == null || url.isBlank() || username == null) {
                setDefaultConfig();
                applyEnvOverrides();
            }

        } catch (Exception e) {
            System.err.println("Error loading database configuration: " + e.getMessage());
            setDefaultConfig();
            applyEnvOverrides();
        }
    }
    
    /**
     * Set default database configuration
     */
    private static void setDefaultConfig() {
        // XAMPP-friendly defaults: MySQL/MariaDB on localhost:3306, root user, empty password
        url = "jdbc:mysql://127.0.0.1:3306/bankease?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
        username = "root";
        password = "";
        driver = "com.mysql.cj.jdbc.Driver";
    }

    /**
     * Apply environment variable overrides, when present
     */
    private static void applyEnvOverrides() {
        String envUrl = System.getenv("DB_URL");
        String envUser = System.getenv("DB_USERNAME");
        String envPass = System.getenv("DB_PASSWORD");
        String envDriver = System.getenv("DB_DRIVER");

        if (envUrl != null && !envUrl.isBlank()) url = envUrl;
        if (envUser != null && !envUser.isBlank()) username = envUser;
        if (envPass != null) password = envPass; // allow empty password override
        if (envDriver != null && !envDriver.isBlank()) driver = envDriver;
    }
    
    /**
     * Get database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(driver);
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Database driver not found: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     * @return true if connection successful, false otherwise
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Database connection test failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get database URL
     * @return database URL
     */
    public static String getUrl() {
        return url;
    }
    
    /**
     * Get database username
     * @return database username
     */
    public static String getUsername() {
        return username;
    }
    
    /**
     * Get database password
     * @return database password
     */
    public static String getPassword() {
        return password;
    }
    
    /**
     * Get database driver
     * @return database driver
     */
    public static String getDriver() {
        return driver;
    }
} 