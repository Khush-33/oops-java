package com.ipl.auction.util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * NEW CLASS (Utility)
 * Loads database configuration from an external .properties file.
 * This is a best practice to avoid hardcoding passwords in the Java code.
 */
public class ConfigLoader {

    private static final String CONFIG_FILE = "config.properties";
    private static Properties properties;

    static {
        properties = new Properties();
        // Try loading from an external file path first
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (IOException ex) {
            // Fallback for when running inside an IDE or packaged JAR
            try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (input == null) {
                    System.err.println("CRITICAL ERROR: Cannot find " + CONFIG_FILE + " in classpath or root folder.");
                    throw new IOException(CONFIG_FILE + " not found.");
                }
                properties.load(input);
            } catch (IOException e) {
                System.err.println("CRITICAL ERROR: Could not load " + CONFIG_FILE);
                e.printStackTrace();
            }
        }
    }

    /**
     * Gets a configuration property value by its key.
     * @param key The name of the property (e.g., "db.url")
     * @return The value of the property as a String.
     */
    public static String getProperty(String key) {
        return properties.getProperty(key);
    }
}