package com.ilja.filestorage.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DatabaseConfig {
    private static final Properties properties = new Properties();

    static {
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("hibernate.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find hibernate.properties!");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load hibernate.properties: ", e);
        }
    }

    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}