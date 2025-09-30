package ua.etherium.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.scheduler.BukkitRunnable;
import ua.etherium.AtheriumEnchants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnimatedGui implements Listener {

    private final AtheriumEnchants plugin;
    private final Player player;
    private final ConfigurationSection config;
    private final Inventory inventory;
    private BukkitRunnable animationTask;

    private final List<Map<?, ?>> animationFrames;
    private final Map<String, ItemStack> staticItems = new HashMap<>();
    private final Map<Integer, String> slotActions = new HashMap<>();


    public AnimatedGui(AtheriumEnchants plugin, Player player, ConfigurationSection config) {
        this.plugin = plugin;
        this.player = player;
        this.config = config;
        this.animationFrames = config.getMapList("animation");

        String title = ChatColor.translateAlternateColorCodes('&', config.getString("title", ""));
        int size = config.getInt("size", 54);
        this.inventory = Bukkit.createInventory(null, size, title);

        parseStaticItems();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    private void parseStaticItems() {
        ConfigurationSection itemsSection = config.getConfigurationSection("items");
        if (itemsSection == null) return;

        for (String key : itemsSection.getKeys(false)) {
            ConfigurationSection itemConfig = itemsSection.getConfigurationSection(key);
            if (itemConfig == null) continue;

            Material material = Material.matchMaterial(itemConfig.getString("material", "STONE"));
            ItemStack item = new ItemStack(material != null ? material : Material.STONE);
            ItemMeta meta = item.getItemMeta();

            if (meta != null) {
                meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', itemConfig.getString("display_name", " ")));
                List<String> lore = itemConfig.getStringList("lore").stream()
                        .map(line -> ChatColor.translateAlternateColorCodes('&', line))
                        .collect(Collectors.toList());
                meta.setLore(lore);
                item.setItemMeta(meta);
            }
            staticItems.put(key, item);
        }
    }

    public void open() {
        player.openInventory(inventory);
        startAnimation();
    }

    private void startAnimation() {
        if (animationFrames == null || animationFrames.isEmpty()) return;

        final Map<Integer, List<String>> timedOpcodes = new HashMap<>();
        for (Map<?, ?> frame : animationFrames) {
            int tick = (int) frame.get("tick");
            List<String> opcodes = (List<String>) frame.get("opcodes");
            timedOpcodes.put(tick, opcodes);
        }

        animationTask = new BukkitRunnable() {
            private int currentTick = 0;

            @Override
            public void run() {
                if (!inventory.getViewers().contains(player)) {
                    this.cancel();
                    return;
                }

                if (timedOpcodes.containsKey(currentTick)) {
                    timedOpcodes.get(currentTick).forEach(AnimatedGui.this::executeOpcode);
                }

                if (currentTick > timedOpcodes.keySet().stream().mapToInt(v -> v).max().orElse(0)) {
                    this.cancel();
                }

                currentTick++;
            }
        };
        animationTask.runTaskTimer(plugin, 0L, 1L);
    }

    private void executeOpcode(String opcode) {
        String[] parts = opcode.split(":", 2);
        if (parts.length < 2) return;

        String command = parts[0].trim();
        String[] args = parts[1].trim().split(" ");
        String key = args[0];

        if (command.equalsIgnoreCase("set")) {
            handleSetOpcode(key, args);
        } else if (command.equalsIgnoreCase("populate_enchants")) {
            handlePopulateOpcode(key);
        }
    }

    private void handleSetOpcode(String itemName, String[] args) {
        ItemStack item = staticItems.get(itemName);
        if (item == null) return;

        for (int i = 1; i < args.length; i++) {
            String[] slotArgs = args[i].split(",");
            for (String slotStr : slotArgs) {
                try {
                    if (slotStr.contains("-")) {
                        String[] range = slotStr.split("-");
                        int start = Integer.parseInt(range[0]);
                        int end = Integer.parseInt(range[1]);
                        for (int s = start; s <= end; s++) {
                            setItem(s, item.clone(), itemName);
                        }
                    } else {
                        int slot = Integer.parseInt(slotStr);
                        setItem(slot, item.clone(), itemName);
                    }
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private void handlePopulateOpcode(String category) {
        List<ua.etherium.enchants.CustomEnchant> enchantsToDisplay = plugin.getEnchantmentManager().getAllEnchantments().stream()
                .filter(e -> e.getTargetItems().stream().anyMatch(target -> matchesCategory(target, category)))
                .collect(Collectors.toList());

        List<Integer> availableSlots = new ArrayList<>();
        ConfigurationSection layoutSection = config.getConfigurationSection("map");
        if (layoutSection != null && layoutSection.contains("e")) {
            String[] layoutRows = config.getStringList("layout").toArray(new String[0]);
            for (int row = 0; row < layoutRows.length; row++) {
                String[] slots = layoutRows[row].split(" ");
                for (int col = 0; col < slots.length; col++) {
                    if (slots[col].equals("e")) {
                        availableSlots.add(row * 9 + col);
                    }
                }
            }
        }

        Iterator<ua.etherium.enchants.CustomEnchant> enchantIterator = enchantsToDisplay.iterator();
        for (int slot : availableSlots) {
            if (!enchantIterator.hasNext()) break;
            ua.etherium.enchants.CustomEnchant enchant = enchantIterator.next();
            ItemStack book = createBookForItem(enchant);
            setItem(slot, book, enchant.getKey());
        }
    }

    private boolean matchesCategory(ua.etherium.enchants.ItemTarget target, String category) {
        switch(category.toLowerCase()) {
            case "weapons":
                return target == ua.etherium.enchants.ItemTarget.SWORDS || target == ua.etherium.enchants.ItemTarget.AXES || target == ua.etherium.enchants.ItemTarget.BOWS || target == ua.etherium.enchants.ItemTarget.CROSSBOWS || target == ua.etherium.enchants.ItemTarget.TRIDENTS;
            case "tools":
                return target == ua.etherium.enchants.ItemTarget.TOOLS || target == ua.etherium.enchants.ItemTarget.PICKAXES || target == ua.etherium.enchants.ItemTarget.AXES || target == ua.etherium.enchants.ItemTarget.SHOVELS || target == ua.etherium.enchants.ItemTarget.HOES;
            case "armor":
                return target == ua.etherium.enchants.ItemTarget.ARMOR || target == ua.etherium.enchants.ItemTarget.HELMETS || target == ua.etherium.enchants.ItemTarget.CHESTPLATES || target == ua.etherium.enchants.ItemTarget.LEGGINGS || target == ua.etherium.enchants.ItemTarget.BOOTS;
            default:
                return false;
        }
    }

    private ItemStack createBookForItem(ua.etherium.enchants.CustomEnchant enchant) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        ItemMeta meta = book.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(enchant.getName());
            List<String> lore = new ArrayList<>(enchant.getDescription());
            lore.add("");
            lore.add(enchant.getRarityDisplay());
            // You can add more dynamic info here, like price
            meta.setLore(lore);
            book.setItemMeta(meta);
        }
        return book;
    }

    private void setItem(int slot, ItemStack item, String itemKey) {
        inventory.setItem(slot, item);
        ConfigurationSection itemConfig = config.getConfigurationSection("items." + itemKey);
        if (itemConfig != null && itemConfig.contains("on_click.commands")) {
            slotActions.put(slot, itemConfig.getStringList("on_click.commands").get(0));
        }
    }

    private void stopAnimation() {
        if (animationTask != null && !animationTask.isCancelled()) {
            animationTask.cancel();
            animationTask = null;
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!event.getInventory().equals(inventory)) return;
        if (!(event.getWhoClicked() instanceof Player)) return;

        event.setCancelled(true);

        Player clicker = (Player) event.getWhoClicked();
        if (!clicker.equals(player)) return;

        String action = slotActions.get(event.getSlot());
        if (action != null) {
            if (action.startsWith("[OPEN]")) {
                String menuId = action.replace("[OPEN]", "").trim();
                plugin.getGuiManager().openMenu(player, menuId);
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getInventory().equals(inventory)) {
            stopAnimation();
            InventoryClickEvent.getHandlerList().unregister(this);
            InventoryCloseEvent.getHandlerList().unregister(this);
        }
    }
}