package ru.toxic_dev.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.FrsMain;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Manages item weight configuration for inventory calculations.
 * Loads and stores weight values for items from a properties file.
 */
public class ItemsWeightConfig {

    private final Properties properties;
    private final File configFile;
    private final Map<String, Float> weightCache;
    public static final float DEFAULT_WEIGHT = 1.0f;

    /**
     * Constructs an ItemsWeightConfig for the specified configuration file.
     * Creates a default config file if it doesn't exist.
     *
     * @param configFile the configuration file path
     */
    public ItemsWeightConfig(File configFile) {

        if (!configFile.exists()) {
            createDefaultConfig(configFile);
        }
        this.configFile = configFile;
        this.properties = new Properties();
        this.weightCache = new HashMap<>();
        loadConfig();
    }

    /**
     * Loads weight values from the configuration file into the cache.
     */
    public void loadConfig() {
        try (FileInputStream input = new FileInputStream(configFile)) {
            properties.load(input);

            for (String key : properties.stringPropertyNames()) {
                try {
                    float weight = Float.parseFloat(properties.getProperty(key));
                    weightCache.put(key, weight);
                } catch (NumberFormatException e) {
                    FrsMain.LOGGER.info("Invalid weight value for item: {} = {}", key, properties.getProperty(key));
                }
            }
        } catch (IOException e) {
            FrsMain.LOGGER.info("Failed to load weight config: {}", e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * Creates a default configuration file with all registered items set to weight 1.0.
     *
     * @param configFile the configuration file to create
     */
    public void createDefaultConfig(File configFile) {
        Properties properties = new Properties();

        try (FileOutputStream output = new FileOutputStream(configFile)) {
            writeComments(output);
            for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
                properties.setProperty(id.toString(), "1.0");
            }

            properties.store(output, "Item Weights Configuration");
        } catch (IOException e) {
            FrsMain.LOGGER.info("Failed to create default weight config: {}", e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Adds any newly registered items to the configuration file with default weight 1.0.
     */
    public void fillConfigWithBaseValues() {
        Properties properties = new Properties();

        try (FileInputStream in = new FileInputStream(configFile)) {
            properties.load(in);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Set<String> existing = properties.stringPropertyNames();
        boolean modified = false;

        for (Identifier id : BuiltInRegistries.ITEM.keySet()) {
            String key = id.toString();
            if (!existing.contains(key)) {
                properties.setProperty(key, "1.0");
                modified = true;
            }
        }

        if (modified) {
            try (FileOutputStream out = new FileOutputStream(configFile)) {
                writeComments(out);
                properties.store(out, "Item Weights Configuration");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Writes comment headers to the configuration file.
     *
     * @param output the file output stream
     */
    private void writeComments(FileOutputStream output) {
        try {
            output.write("# Minecraft Item Weights Configuration\n".getBytes());
            output.write("# Format: modid\\:item_id=weight (weight is a floating point number)\n".getBytes());
            output.write("# Default weight for unspecified items is 1.0\n".getBytes());
            output.write("# \n".getBytes());
            output.write("# Examples:\n".getBytes());
            output.write("# minecraft\\:iron_ingot=0.5\n".getBytes());
            output.write("# modid\\:mod_item=0.7\n".getBytes());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the weight for a specific item ID.
     *
     * @param itemId the item identifier string
     * @return the weight value, or DEFAULT_WEIGHT if not found
     */
    public float getWeight(String itemId) {
        return weightCache.getOrDefault(itemId, DEFAULT_WEIGHT);
    }

    /**
     * Returns the weight for a specific item identifier.
     *
     * @param identifier the item identifier
     * @return the weight value, or DEFAULT_WEIGHT if not found
     */
    public float getWeight(Identifier identifier) {
        return getWeight(identifier.toString());
    }
}