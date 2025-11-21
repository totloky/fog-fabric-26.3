package ru.toxic_dev.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {
    private final Properties properties;
    private final File configFile;

    public String url;
    public String user;
    public String password;

    public Config(File configFile) {
        if (configFile.exists()) {
            this.configFile = configFile;
            this.properties = new Properties();
            loadConfig();
        } else {
            createConfigFile(configFile);
            this.configFile = configFile;
            this.properties = new Properties();
            loadConfig();
        }
    }

    public void loadConfig() {
        if (configFile.exists()) {
            try (FileInputStream input = new FileInputStream(configFile)) {
                properties.load(input);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Загрузка значений из Properties
        url = properties.getProperty("url");
        user = properties.getProperty("user");
        password = properties.getProperty("password");
    }

    public void createConfigFile(File configFile) {
        Properties properties = new Properties();

        properties.setProperty("url", "");
        properties.setProperty("user", "");
        properties.setProperty("password", "");

        // Сохраняем в файл config/frs.properties
        try (FileOutputStream output = new FileOutputStream(configFile)) {
            // Второй аргумент — это комментарий, который будет записан в начале файла
            properties.store(output, "Database connection properties");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}