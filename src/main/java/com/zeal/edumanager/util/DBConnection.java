package com.zeal.edumanager.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import org.apache.commons.dbcp2.BasicDataSource;

/**
 * DBConnection
 * -----------------------------------------------------------------------
 * Singleton utility class that provides pooled JDBC connections to every
 * DAO in the application.
 * <p>
 * Configuration (driver class, URL, username, password, pool sizing) is
 * read once from {@code db.properties} on the classpath - no database
 * credentials are hardcoded anywhere in this class or in any other Java
 * file in the project.
 * <p>
 * Implementation notes:
 * <ul>
 * <li>Uses the "initialization-on-demand holder" idiom for thread-safe,
 * lazy singleton creation without needing {@code synchronized}.</li>
 * <li>Uses Apache Commons DBCP2 {@link BasicDataSource} for connection
 * pooling instead of opening a new physical connection per
 * request.</li>
 * </ul>
 * <p>
 * Typical usage inside a DAO:
 * 
 * <pre>{@code
 * try (Connection con = DBConnection.getInstance().getConnection()) {
 *     // use con with a PreparedStatement
 * }
 * }</pre>
 * 
 * -----------------------------------------------------------------------
 */
public final class DBConnection {

    /** Name of the properties file expected on the classpath. */
    private static final String CONFIG_FILE = "db.properties";

    /** The shared, pooled data source for the entire application. */
    private final BasicDataSource dataSource;

    /**
     * Private constructor - loads db.properties and builds the
     * connection pool. Only ever invoked once, by the holder class below.
     */
    private DBConnection() {
        Properties props = loadProperties();
        this.dataSource = buildDataSource(props);
    }

    /**
     * Holder class - not loaded into memory until
     * {@link DBConnection#getInstance()} is called for the first time.
     * This guarantees thread-safe, lazy singleton initialization.
     */
    private static class Holder {
        private static final DBConnection INSTANCE = new DBConnection();
    }

    /**
     * Returns the single shared instance of DBConnection.
     *
     * @return the singleton DBConnection instance
     */
    public static DBConnection getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Reads db.properties from the classpath into a Properties object.
     *
     * @return the loaded Properties
     * @throws RuntimeException if the file is missing or unreadable -
     *                          the application cannot function without a valid DB
     *                          config,
     *                          so this fails fast at startup rather than at first
     *                          query.
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new IOException(CONFIG_FILE + " was not found on the classpath. " +
                        "Ensure it exists under src/main/resources.");
            }
            props.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load database configuration from " + CONFIG_FILE, e);
        }
        return props;
    }

    /**
     * Builds and configures the DBCP2 connection pool from the given
     * properties.
     *
     * @param props the properties loaded from db.properties
     * @return a fully configured BasicDataSource
     * @throws RuntimeException if required properties are missing/invalid
     */
    private BasicDataSource buildDataSource(Properties props) {
        try {
            BasicDataSource ds = new BasicDataSource();
            ds.setDriverClassName(requireProperty(props, "db.driver"));
            ds.setUrl(requireProperty(props, "db.url"));
            ds.setUsername(requireProperty(props, "db.username"));
            ds.setPassword(props.getProperty("db.password", ""));

            ds.setInitialSize(parseIntOrDefault(props.getProperty("db.pool.initialSize"), 5));
            ds.setMaxTotal(parseIntOrDefault(props.getProperty("db.pool.maxTotal"), 20));
            ds.setMaxIdle(parseIntOrDefault(props.getProperty("db.pool.maxIdle"), 10));
            ds.setMinIdle(parseIntOrDefault(props.getProperty("db.pool.minIdle"), 5));

            return ds;
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid database configuration in " + CONFIG_FILE, e);
        }
    }

    /**
     * Fetches a required property, throwing a clear error if it is
     * missing rather than silently proceeding with a null value.
     */
    private String requireProperty(Properties props, String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing required property '" + key + "' in " + CONFIG_FILE);
        }
        return value.trim();
    }

    /**
     * Parses an integer property, falling back to a default if the
     * value is null or not a valid number.
     */
    private int parseIntOrDefault(String value, int defaultValue) {
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Retrieves a pooled JDBC connection from the shared data source.
     * <p>
     * Callers must close the returned connection (ideally via
     * try-with-resources) - doing so returns it to the pool rather than
     * physically closing the socket.
     *
     * @return an active, pooled database Connection
     * @throws SQLException if a connection cannot be obtained from the pool
     */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /**
     * Cleanly shuts down the connection pool. Should be called once,
     * typically from a ServletContextListener on application shutdown.
     */
    public void closePool() {
        try {
            dataSource.close();
        } catch (SQLException e) {
            // Log and continue - failure to close the pool on shutdown
            // should not crash the undeploy process.
            System.err.println("Error closing DBCP2 connection pool: " + e.getMessage());
        }
    }
}
