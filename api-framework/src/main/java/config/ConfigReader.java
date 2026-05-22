package config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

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
            log.warn("Falling back to default config.properties");
            try (FileInputStream fis = new FileInputStream("src/test/resources/config/config.properties")) {
                properties.load(fis);
            } catch (IOException ex) {
                throw new RuntimeException("No config file found", ex);
            }
        }
    }

    private ConfigReader() {}

    public static String get(String key) {
        String value = System.getProperty(key);  // CLI wins
        if (value == null || value.isEmpty()) {
            value = properties.getProperty(key);
        }
        if (value == null) throw new RuntimeException("Missing property: " + key);
        return value;
    }

    public static String get(String key, String defaultValue) {
        try { return get(key); } catch (RuntimeException e) { return defaultValue; }
    }

    public static int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }
}
