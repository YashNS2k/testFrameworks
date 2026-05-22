package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Singleton config reader.
 *
 * Resolution order for any property:
 *   1. -D system property from CLI / Maven  (highest priority)
 *   2. config-${env}.properties
 *   3. defaultValue passed to get()
 */
public final class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);
    private static final Properties properties = new Properties();

    static {
        String env = System.getProperty("env", "qa");
        String fileName = "src/test/resources/config/config-" + env + ".properties";
        log.info("Loading config: {}", fileName);

        try (FileInputStream fis = new FileInputStream(fileName)) {
            properties.load(fis);
        } catch (IOException e) {
            log.warn("Env config not found ({}), falling back to config.properties", fileName);
            try (FileInputStream fis = new FileInputStream("src/test/resources/config/config.properties")) {
                properties.load(fis);
            } catch (IOException ex) {
                throw new RuntimeException("Failed to load any config file", ex);
            }
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        String value = System.getProperty(key);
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

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }
}
