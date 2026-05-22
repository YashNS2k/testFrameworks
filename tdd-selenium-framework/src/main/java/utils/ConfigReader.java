package utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Singleton config reader. Loads config.properties once per JVM.
 *
 * Interview talking points:
 * - Why singleton: avoid re-reading file on every getProperty() call
 * - Why static block: initialize before any test thread touches it
 * - Environment override: -Denv=qa  picks config-qa.properties
 */
public final class ConfigReader {

    private static final Properties properties = new Properties();

    static {
        String env = System.getProperty("env", "qa");
        String fileName = "src/test/resources/config-" + env + ".properties";

        try (FileInputStream fis = new FileInputStream(fileName)) {
            properties.load(fis);
        } catch (IOException e) {
            // Fallback to default
            try (FileInputStream fis = new FileInputStream("src/test/resources/config.properties")) {
                properties.load(fis);
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load config file", ex);
            }
        }
    }

    private ConfigReader() {
        // Prevent instantiation
    }

    public static String get(String key) {
        String value = System.getProperty(key);  // CLI override takes priority
        if (value == null || value.isEmpty()) {
            value = properties.getProperty(key);
        }
        if (value == null) {
            throw new RuntimeException("Property not found: " + key);
        }
        return value;
    }

    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (RuntimeException e) {
            return defaultValue;
        }
    }
}
