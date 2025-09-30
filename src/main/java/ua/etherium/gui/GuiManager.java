package ua.etherium.gui;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import ua.etherium.AtheriumEnchants;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class GuiManager {

    private final AtheriumEnchants plugin;
    private final Map<String, FileConfiguration> menuConfigs = new HashMap<>();

    public GuiManager(AtheriumEnchants plugin) {
        this.plugin = plugin;
        loadMenuConfigurations();
    }

    public void loadMenuConfigurations() {
        menuConfigs.clear();
        File menuFolder = new File(plugin.getDataFolder(), "menus");
        if (!menuFolder.exists()) {
            menuFolder.mkdirs();
            // Save default menus from resources
            plugin.saveResource("menus/main.yml", false);
            plugin.saveResource("menus/weapons.yml", false);
            plugin.saveResource("menus/tools.yml", false);
            plugin.saveResource("menus/armor.yml", false);
        }

        File[] menuFiles = menuFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (menuFiles == null) return;

        for (File menuFile : menuFiles) {
            String menuId = menuFile.getName().replace(".yml", "");
            FileConfiguration menuConfig = YamlConfiguration.loadConfiguration(menuFile);
            menuConfigs.put(menuId, menuConfig);
            plugin.getLogger().info("Loaded menu: " + menuId);
        }
    }

    public FileConfiguration getMenuConfig(String menuId) {
        return menuConfigs.get(menuId);
    }

    public void openMenu(Player player, String menuId) {
        FileConfiguration menuConfig = getMenuConfig(menuId);
        if (menuConfig == null) {
            player.sendMessage(ChatColor.RED + "Menu '" + menuId + "' not found!");
            return;
        }

        AnimatedGui gui = new AnimatedGui(plugin, player, menuConfig);
        gui.open();
    }
}