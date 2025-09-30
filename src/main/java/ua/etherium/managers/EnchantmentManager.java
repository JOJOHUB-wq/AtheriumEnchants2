package ua.etherium.managers;

import org.bukkit.configuration.ConfigurationSection;
import ua.etherium.AtheriumEnchants;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import ua.etherium.AtheriumEnchants;
import ua.etherium.enchants.CustomEnchant;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class EnchantmentManager {

    private final AtheriumEnchants plugin;
    private final Map<String, CustomEnchant> enchantments = new HashMap<>();

    public EnchantmentManager(AtheriumEnchants plugin) {
        this.plugin = plugin;
    }

    public void loadEnchantments() {
        enchantments.clear();
        ConfigurationSection enchantsSection = plugin.getConfigManager().getEnchantsConfig().getRoot();
        if (enchantsSection == null) return;

        Set<String> keys = enchantsSection.getKeys(false);
        for (String key : keys) {
            ConfigurationSection enchantConfig = enchantsSection.getConfigurationSection(key);
            if (enchantConfig != null && enchantConfig.getBoolean("enabled", false)) {
                // Use GenericEnchant for now. Later, we can use a factory
                // to create specific classes for enchants with special logic.
                CustomEnchant enchant = new ua.etherium.enchants.GenericEnchant(key, enchantConfig);
                enchantments.put(key.toLowerCase(), enchant);
            }
        }
    }

    public CustomEnchant getEnchantment(String key) {
        return enchantments.get(key.toLowerCase());
    }

    public Set<CustomEnchant> getAllEnchantments() {
        return Set.copyOf(enchantments.values());
    }

    public Set<CustomEnchant> getApplicableEnchantments(org.bukkit.inventory.ItemStack item) {
        return enchantments.values().stream()
                .filter(enchant -> enchant.canEnchantItem(item))
                .collect(Collectors.toSet());
    }

    public Map<CustomEnchant, Integer> getEnchantsOnItem(ItemStack item) {
        Map<CustomEnchant, Integer> itemEnchants = new HashMap<>();
        if (item == null || !item.hasItemMeta() || !item.getItemMeta().hasLore()) {
            return itemEnchants;
        }

        List<String> lore = item.getItemMeta().getLore();
        if (lore == null) return itemEnchants;

        for (String line : lore) {
            String strippedLine = org.bukkit.ChatColor.stripColor(line);
            for (CustomEnchant enchant : enchantments.values()) {
                String enchantName = org.bukkit.ChatColor.stripColor(enchant.getName());
                if (strippedLine.startsWith(enchantName)) {
                    String levelStr = strippedLine.substring(enchantName.length()).trim();
                    int level = ua.etherium.enchants.CustomEnchant.fromRoman(levelStr);
                    if (level > 0) {
                        itemEnchants.put(enchant, level);
                        break;
                    }
                }
            }
        }
        return itemEnchants;
    }
}