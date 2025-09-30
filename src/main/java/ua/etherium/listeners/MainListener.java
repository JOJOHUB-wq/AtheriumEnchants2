package ua.etherium.listeners;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import ua.etherium.AtheriumEnchants;
import ua.etherium.enchants.CustomEnchant;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class MainListener implements Listener {

    private final AtheriumEnchants plugin;
    private final Set<UUID> processing = new HashSet<>();

    public MainListener(AtheriumEnchants plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL || processing.contains(player.getUniqueId())) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        Map<CustomEnchant, Integer> enchants = plugin.getEnchantmentManager().getEnchantsOnItem(tool);

        if (enchants.isEmpty()) {
            return;
        }

        processing.add(player.getUniqueId());
        try {
            handleBlastMining(player, tool, event.getBlock(), enchants);
            handleTimber(player, tool, event.getBlock(), enchants);
        } finally {
            processing.remove(player.getUniqueId());
        }
    }

    private void handleBlastMining(Player player, ItemStack tool, Block centerBlock, Map<CustomEnchant, Integer> enchants) {
        CustomEnchant blastMining = plugin.getEnchantmentManager().getEnchantment("blast_mining");
        if (blastMining == null || !enchants.containsKey(blastMining)) {
            return;
        }

        int level = enchants.get(blastMining);
        org.bukkit.configuration.ConfigurationSection enchantConfig = plugin.getConfigManager().getEnchantsConfig().getConfigurationSection("blast_mining");
        int radiusX = enchantConfig.getInt("levels." + level + ".radius_x", 1);
        int radiusY = enchantConfig.getInt("levels." + level + ".radius_y", 1);
        int radiusZ = enchantConfig.getInt("levels." + level + ".radius_z", 1);

        String toolType = getToolType(tool.getType());
        Set<Material> breakable = new HashSet<>();
        enchantConfig.getStringList("destroyable_blocks." + toolType)
                .forEach(mat -> breakable.add(Material.matchMaterial(mat)));

        Location loc = centerBlock.getLocation();
        for (int x = -radiusX; x <= radiusX; x++) {
            for (int y = -radiusY; y <= radiusY; y++) {
                for (int z = -radiusZ; z <= radiusZ; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    Block currentBlock = loc.clone().add(x, y, z).getBlock();
                    if (breakable.contains(currentBlock.getType())) {
                        currentBlock.breakNaturally(tool);
                    }
                }
            }
        }
    }

    private String getToolType(Material material) {
        String name = material.name();
        if (name.contains("PICKAXE")) return "PICKAXE";
        if (name.contains("SHOVEL")) return "SHOVEL";
        if (name.contains("AXE")) return "AXE";
        return "DEFAULT";
    }

    private void handleTimber(Player player, ItemStack tool, Block startBlock, Map<CustomEnchant, Integer> enchants) {
        CustomEnchant timber = plugin.getEnchantmentManager().getEnchantment("timber");
        if (timber == null || !enchants.containsKey(timber) || !isLog(startBlock.getType())) {
            return;
        }

        int level = enchants.get(timber);
        org.bukkit.configuration.ConfigurationSection enchantConfig = plugin.getConfigManager().getEnchantsConfig().getConfigurationSection("timber");
        int blockLimit = enchantConfig.getInt("levels." + level + ".block_limit", 50);
        long animationDelay = enchantConfig.getLong("levels." + level + ".animation_delay", 1);

        Set<Block> treeBlocks = findTree(startBlock, blockLimit);

        new BukkitRunnable() {
            private final Iterator<Block> iterator = treeBlocks.iterator();

            @Override
            public void run() {
                if (!iterator.hasNext()) {
                    this.cancel();
                    return;
                }
                iterator.next().breakNaturally(tool);
            }
        }.runTaskTimer(plugin, 0L, animationDelay);
    }

    private Set<Block> findTree(Block startBlock, int limit) {
        Set<Block> found = new HashSet<>();
        Queue<Block> toCheck = new LinkedList<>();

        toCheck.add(startBlock);

        while (!toCheck.isEmpty() && found.size() < limit) {
            Block current = toCheck.poll();
            if (!isLog(current.getType()) && !isLeaf(current.getType())) {
                continue;
            }
            found.add(current);

            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) continue;
                        Block neighbor = current.getRelative(x, y, z);
                        if (!found.contains(neighbor) && (isLog(neighbor.getType()) || isLeaf(neighbor.getType()))) {
                            toCheck.add(neighbor);
                        }
                    }
                }
            }
        }
        return found;
    }

    private boolean isLog(Material material) {
        return material.name().endsWith("_LOG") || material.name().endsWith("_WOOD");
    }

    private boolean isLeaf(Material material) {
        return material.name().endsWith("_LEAVES");
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getDamager();
        ItemStack weapon = player.getInventory().getItemInMainHand();
        Map<CustomEnchant, Integer> enchants = plugin.getEnchantmentManager().getEnchantsOnItem(weapon);

        if (enchants.isEmpty()) {
            return;
        }

        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        LivingEntity victim = (LivingEntity) event.getEntity();

        handleVampirism(player, enchants);
        handleToxic(victim, enchants);
    }

    private void handleVampirism(Player player, Map<CustomEnchant, Integer> enchants) {
        CustomEnchant enchant = plugin.getEnchantmentManager().getEnchantment("vampirism");
        if (enchant == null || !enchants.containsKey(enchant)) return;

        int level = enchants.get(enchant);
        org.bukkit.configuration.ConfigurationSection config = plugin.getConfigManager().getEnchantsConfig()
                .getConfigurationSection("vampirism.levels." + level);
        if (config == null) return;

        if (Math.random() * 100 < config.getDouble("chance")) {
            double healAmount = config.getDouble("heal_amount");
            double maxHealth = player.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
            player.setHealth(Math.min(player.getHealth() + healAmount, maxHealth));
        }
    }

    private void handleToxic(LivingEntity victim, Map<CustomEnchant, Integer> enchants) {
        CustomEnchant enchant = plugin.getEnchantmentManager().getEnchantment("toxic");
        if (enchant == null || !enchants.containsKey(enchant)) return;

        int level = enchants.get(enchant);
        org.bukkit.configuration.ConfigurationSection config = plugin.getConfigManager().getEnchantsConfig()
                .getConfigurationSection("toxic.levels." + level);
        if (config == null) return;

        if (Math.random() * 100 < config.getDouble("chance")) {
            int duration = config.getInt("duration");
            int amplifier = config.getInt("amplifier");
            victim.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, amplifier));
        }
    }

    @EventHandler
    public void onPlayerToggleFlight(PlayerToggleFlightEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() != GameMode.SURVIVAL) {
            return;
        }

        ItemStack boots = player.getInventory().getBoots();
        Map<CustomEnchant, Integer> enchants = plugin.getEnchantmentManager().getEnchantsOnItem(boots);

        CustomEnchant springs = plugin.getEnchantmentManager().getEnchantment("springs");
        if (springs == null || !enchants.containsKey(springs)) {
            return;
        }

        event.setCancelled(true);
        player.setAllowFlight(false);
        player.setFlying(false);

        int level = enchants.get(springs);
        org.bukkit.configuration.ConfigurationSection config = plugin.getConfigManager().getEnchantsConfig()
                .getConfigurationSection("springs.levels." + level);
        if (config == null) return;

        double velocity = config.getDouble("jump_velocity", 1.0);
        player.setVelocity(player.getLocation().getDirection().multiply(0.2).setY(velocity));
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.SURVIVAL &&
                !player.getAllowFlight() &&
                player.getLocation().subtract(0, 1, 0).getBlock().getType() != Material.AIR) {
            ItemStack boots = player.getInventory().getBoots();
            Map<CustomEnchant, Integer> enchants = plugin.getEnchantmentManager().getEnchantsOnItem(boots);
            CustomEnchant springs = plugin.getEnchantmentManager().getEnchantment("springs");
            if (springs != null && enchants.containsKey(springs)) {
                player.setAllowFlight(true);
            }
        }
    }
}