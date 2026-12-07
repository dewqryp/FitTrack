package org.dewqryp.fittrack.ui.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties properties = new Properties();

    static  {
        try (InputStream inputStream = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if(inputStream == null){
                throw new RuntimeException("Config file not found!");
            }
            properties.load(Objects.requireNonNull(inputStream));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private ConfigReader() {}

    public static String getProperty(String key){
        String value = properties.getProperty(key);
        if(value == null || value.isBlank()){
            throw new IllegalStateException(String.format("Property '%s' not found!", key));
        }
        return value;
    }
}
