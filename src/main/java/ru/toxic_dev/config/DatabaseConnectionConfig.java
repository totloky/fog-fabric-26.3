package ru.toxic_dev.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Manages database configuration properties for the application.
 * <p>
 * This class handles loading and storing configuration data from a properties file.
 * It provides access to database connection parameters such as URL, username, and password.
 * If the configuration file doesn't exist, it automatically creates one with default empty values.
 * </p>
 */
public class DatabaseConnectionConfig {

    private final Properties properties;
    private final File configFile;

    /**
     * The database connection URL.
     * <p>
     * Example formats:
     * <ul>
     *   <li>jdbc:mysql://localhost:3306/database_name</li>
     *   <li>jdbc:postgresql://localhost:5432/database_name</li>
     * </ul>
     */
    public String url;
    public String user;
    public String password;

    /**
     * Constructs a new Config instance for the specified configuration file.
     * <p>
     * If the configuration file exists, it loads the properties from it.
     * If the file doesn't exist, it creates a new configuration file with default empty values.
     * </p>
     *
     * @param configFile the configuration file to read from or write to
     */
    public DatabaseConnectionConfig(File configFile) {
        if (!configFile.exists()) {
            createDefaultConfig(configFile);
        }
        this.configFile = configFile;
        this.properties = new Properties();
        loadConfig();
    }

    /**
     * Loads database configuration properties from the configuration file.
     * <p>
     * This method reads the properties file and populates the url, user, and password fields.
     * If the file doesn't exist or an error occurs during loading, the method silently fails
     * and fields may remain null or unchanged.
     * </p>
     * <p>
     * The following properties are loaded:
     * <ul>
     *   <li>"url" - Database connection URL</li>
     *   <li>"user" - Database username</li>
     *   <li>"password" - Database password</li>
     * </ul>
     * </p>
     */
    public void loadConfig() {
        if (configFile.exists()) {
            try (FileInputStream input = new FileInputStream(configFile)) {
                properties.load(input);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        url = properties.getProperty("url");
        user = properties.getProperty("user");
        password = properties.getProperty("password");
    }

    /**
     * Creates a new configuration file with default empty properties.
     * <p>
     * This method generates a properties file containing the following keys with empty string values:
     * <ul>
     *   <li>url - Database connection URL (empty by default)</li>
     *   <li>user - Database username (empty by default)</li>
     *   <li>password - Database password (empty by default)</li>
     * </ul>
     * The file includes a comment header indicating it's for database connection properties.
     * </p>
     *
     * @param configFile the path to the configuration file to create
     */
    public void createDefaultConfig(File configFile) {
        Properties properties = new Properties();

        properties.setProperty("url", "");
        properties.setProperty("user", "");
        properties.setProperty("password", "");

        try (FileOutputStream output = new FileOutputStream(configFile)) {
            properties.store(output, "Database connection properties");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}