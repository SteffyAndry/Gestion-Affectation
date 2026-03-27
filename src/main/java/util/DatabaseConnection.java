package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class for managing database connections.
 */
public class DatabaseConnection {
    /**
     * Loads database connection properties from db.properties file.
     * @return Properties object containing database configuration.
     * @throws IOException If the properties file cannot be found or read.
     */
    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream is = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new IOException("Cannot find db.properties in the classpath. Ensure it is in src/main/resources.");
            }
            props.load(is);
        }
        return props;
    }

    /**
     * Establishes a connection to the database using properties from db.properties.
     * @return A database connection.
     * @throws SQLException If a database error occurs or properties cannot be loaded.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Properties props = loadProperties();
            String url = props.getProperty("jdbc.url");
            String user = props.getProperty("jdbc.user");
            String password = props.getProperty("jdbc.password");

            if (url == null || user == null || password == null) {
                throw new SQLException("Missing required properties (jdbc.url, jdbc.user, or jdbc.password) in db.properties.");
            }

            return DriverManager.getConnection(url, user, password);
        } catch (IOException e) {
            throw new SQLException("Error loading database properties: " + e.getMessage(), e);
        }
    }
}