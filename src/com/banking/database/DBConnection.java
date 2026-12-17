package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates MySQL connections using DriverManager.
 * Settings come from resources/db.properties (file path first, then classpath).
 */
public class DBConnection {

    private static final String FILE_PATH = "resources/db.properties";
    private static final String CLASSPATH_NAME = "db.properties";

    private static Properties props;

    private DBConnection() {
    }

    // Opens a NEW connection. Callers must close it (use try-with-resources). 
    public static Connection getConnection() throws SQLException {
        Properties p = loadProperties();
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.username"),
                p.getProperty("db.password"));
    }

    //Returns true when a connection can be opened; prints the reason when it cannot. 
    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (SQLException | IllegalStateException e) {
            System.out.println("Database connection failed: " + e.getMessage());
            return false;
        }
    }

    private static synchronized Properties loadProperties() {
        if (props != null) {
            return props;
        }
        Properties loaded = new Properties();
        try {
            if (Files.exists(Paths.get(FILE_PATH))) {
                try (InputStream in = Files.newInputStream(Paths.get(FILE_PATH))) {
                    loaded.load(in);
                }
            } else {
                try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(CLASSPATH_NAME)) {
                    if (in == null) {
                        throw new IllegalStateException("db.properties not found (looked in "
                                + FILE_PATH + " and on the classpath).");
                    }
                    loaded.load(in);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read db.properties: " + e.getMessage(), e);
        }
        props = loaded;
        return props;
    }
}