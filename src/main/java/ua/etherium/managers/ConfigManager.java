package ua.etherium.managers;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ua.etherium.AtheriumEnchants;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.logging.Level;

public class ConfigManager {

    private final AtheriumEnchants plugin;
    private FileConfiguration enchantsConfig = null;
    private File enchantsFile = null;

    public ConfigManager(AtheriumEnchants plugin) {
        this.plugin = plugin;
        saveDefaultEnchantsConfig();
    }

    public void reloadConfigs() {
        if (enchantsFile == null) {
            enchantsFile = new File(plugin.getDataFolder(), "enchants.yml");
        }
        enchantsConfig = YamlConfiguration.loadConfiguration(enchantsFile);

        InputStream defaultStream = plugin.getResource("enchants.yml");
        if (defaultStream != null) {
            YamlConfiguration defaultConfig = YamlConfiguration.loadConfiguration(new InputStreamReader(defaultStream));
            enchantsConfig.setDefaults(defaultConfig);
        }
    }

    public FileConfiguration getEnchantsConfig() {
        if (enchantsConfig == null) {
            reloadConfigs();
        }
        return enchantsConfig;
    }

    public void saveDefaultEnchantsConfig() {
        if (enchantsFile == null) {
            enchantsFile = new File(plugin.getDataFolder(), "enchants.yml");
        }
        if (!enchantsFile.exists()) {
            plugin.saveResource("enchants.yml", false);
        }
    }
}