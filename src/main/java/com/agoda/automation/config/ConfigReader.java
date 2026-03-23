package com.agoda.automation.config;

import com.agoda.automation.utils.LoggerUtils;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            properties.load(fis);
            LoggerUtils.info("Configuration loaded successfully");
        } catch (IOException e) {
            LoggerUtils.error("Failed to load config.properties: " + e.getMessage());
            throw new RuntimeException("Could not load config.properties", e);
        }
    }

    public static String getProperty(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            LoggerUtils.warn("Property '" + key + "' not found in config.properties");
        }
        return value;
    }

    public static String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}
