package ua.etherium;

import org.bukkit.plugin.java.JavaPlugin;
import ua.etherium.commands.CommandManager;
import ua.etherium.managers.ConfigManager;
import ua.etherium.managers.EnchantmentManager;
import ua.etherium.gui.GuiManager;

public final class AtheriumEnchants extends JavaPlugin {

    private ConfigManager configManager;
    private EnchantmentManager enchantmentManager;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        // Initialize managers
        configManager = new ConfigManager(this);
        enchantmentManager = new EnchantmentManager(this);
        guiManager = new GuiManager(this);

        // Load configurations and enchantments
        configManager.reloadConfigs();
        enchantmentManager.loadEnchantments();

        // Register commands
        CommandManager commandManager = new CommandManager(this);
        this.getCommand("atheriumenchants").setExecutor(commandManager);
        this.getCommand("atheriumenchants").setTabCompleter(commandManager);

        // Register listeners
        getServer().getPluginManager().registerEvents(new ua.etherium.listeners.MainListener(this), this);

        getLogger().info("AtheriumEnchants has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("AtheriumEnchants has been disabled!");
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public EnchantmentManager getEnchantmentManager() {
        return enchantmentManager;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }
}