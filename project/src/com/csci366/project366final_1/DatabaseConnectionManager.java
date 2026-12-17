package com.csci366.project366final_1;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnectionManager {
    private static String CONFIG_FILE = "config/database.properties";

    private DatabaseConnectionManager() {
    }

    public static Connection getConnection() throws IOException, SQLException {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(Paths.get(CONFIG_FILE))) {
            properties.load(input);
        }
        String url = properties.getProperty("jdbcURL");
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");
        return DriverManager.getConnection(url, username, password);
    }
}
