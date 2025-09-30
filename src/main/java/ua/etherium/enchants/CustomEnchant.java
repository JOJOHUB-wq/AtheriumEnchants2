package ua.etherium.enchants;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class CustomEnchant {

    protected final String key;
    protected final boolean enabled;
    protected final String name;
    protected final List<String> description;
    protected final int maxLevel;
    protected final int anvilCost;
    protected final Set<ItemTarget> targetItems;
    protected final Set<String> conflicts;
    protected final Rarity rarity;
    protected final String rarityDisplay;
    protected final boolean tableEnabled;
    protected final int tableChanceWeight;
    protected final int tableMinLevel;
    protected final boolean purchaseEnabled;
    protected final double purchasePrice;
    protected final ConfigurationSection levelsConfig;

    public CustomEnchant(String key, ConfigurationSection config) {
        this.key = key;
        this.enabled = config.getBoolean("enabled", false);
        this.name = ChatColor.translateAlternateColorCodes('&', config.getString("name", ""));
        this.description = config.getStringList("description").stream()
                .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                .collect(Collectors.toList());
        this.maxLevel = config.getInt("max_level", 1);
        this.anvilCost = config.getInt("anvil_cost", 1);
        this.targetItems = ItemTarget.fromStringList(config.getStringList("target_items"));
        this.conflicts = Set.copyOf(config.getStringList("conflicts"));
        this.rarity = Rarity.valueOf(config.getString("rarity", "COMMON").toUpperCase());
        this.rarityDisplay = ChatColor.translateAlternateColorCodes('&', config.getString("rarity_display", ""));
        this.tableEnabled = config.getBoolean("table.enabled", false);
        this.tableChanceWeight = config.getInt("table.chance_weight", 1);
        this.tableMinLevel = config.getInt("table.min_level", 1);
        this.purchaseEnabled = config.getBoolean("purchase.enabled", false);
        this.purchasePrice = config.getDouble("purchase.price", 0);
        this.levelsConfig = config.getConfigurationSection("levels");
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public List<String> getDescription() {
        return description;
    }

    public String getRarityDisplay() {
        return rarityDisplay;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public Set<ItemTarget> getTargetItems() {
        return targetItems;
    }

    public boolean canEnchantItem(ItemStack item) {
        if (item == null) return false;
        for (ItemTarget target : targetItems) {
            if (target.isCompatible(item.getType())) {
                return true;
            }
        }
        return false;
    }

    public void applyToItem(ItemStack item, int level) {
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            List<String> lore = meta.hasLore() ? meta.getLore() : new java.util.ArrayList<>();
            lore.add(this.name + " " + toRoman(level));
            meta.setLore(lore);
            meta.addEnchant(org.bukkit.enchantments.Enchantment.LURE, 1, true);
            meta.addItemFlags(ItemFlag.HIDE_ENCHANTS);
            item.setItemMeta(meta);
        }
    }

    public static String toRoman(int number) {
        if (number < 1 || number > 10) {
            return String.valueOf(number);
        }
        String[] roman = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        return roman[number - 1];
    }

    public static int fromRoman(String roman) {
        switch (roman.toUpperCase()) {
            case "I": return 1;
            case "II": return 2;
            case "III": return 3;
            case "IV": return 4;
            case "V": return 5;
            case "VI": return 6;
            case "VII": return 7;
            case "VIII": return 8;
            case "IX": return 9;
            case "X": return 10;
            default:
                try {
                    return Integer.parseInt(roman);
                } catch (NumberFormatException e) {
                    return 0;
                }
        }
    }
}