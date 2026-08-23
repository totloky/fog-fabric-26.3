package ru.toxic_dev.config;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import ru.toxic_dev.FrsMain;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

public class ItemsWeightConfig {

    private final Properties properties;
    private final File configFile;
    private final Map<String, Float> weightCache;
    public static final float DEFAULT_WEIGHT = 1.0f;

    public ItemsWeightConfig(File configFile) {

        if (!configFile.exists()) {
            createDefaultConfig(configFile);
        }
        this.configFile = configFile;
        this.properties = new Properties();
        this.weightCache = new HashMap<>();
        loadConfig();
    }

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

    public float getWeight(String itemId) {
        return weightCache.getOrDefault(itemId, DEFAULT_WEIGHT);
    }

    public float getWeight(Identifier identifier) {
        return getWeight(identifier.toString());
    }
}