package ua.etherium.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import ua.etherium.AtheriumEnchants;
import ua.etherium.enchants.CustomEnchant;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class CommandManager implements CommandExecutor, TabCompleter {

    private final AtheriumEnchants plugin;

    public CommandManager(AtheriumEnchants plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            // TODO: Send help message or open menu
            sender.sendMessage("Please specify a subcommand.");
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "reload":
                return handleReload(sender);
            case "menu":
                return handleMenu(sender);
            case "give":
                return handleGive(sender, args);
            case "enchant":
                return handleEnchant(sender, args);
            default:
                sender.sendMessage("Unknown subcommand.");
                return true;
        }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        if (args.length == 1) {
            List<String> subCommands = List.of("reload", "menu", "give", "enchant");
            for (String sub : subCommands) {
                if (sub.startsWith(args[0].toLowerCase())) {
                    completions.add(sub);
                }
            }
            return completions;
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("give")) {
                return Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .filter(name -> name.toLowerCase().startsWith(args[1].toLowerCase()))
                        .collect(Collectors.toList());
            }
            if (args[0].equalsIgnoreCase("enchant")) {
                if (sender instanceof Player) {
                    Player player = (Player) sender;
                    ItemStack item = player.getInventory().getItemInMainHand();
                    return plugin.getEnchantmentManager().getApplicableEnchantments(item).stream()
                            .map(CustomEnchant::getKey)
                            .filter(key -> key.toLowerCase().startsWith(args[1].toLowerCase()))
                            .collect(Collectors.toList());
                }
            }
        }

        if (args.length == 3) {
            if (args[0].equalsIgnoreCase("give")) {
                 return plugin.getEnchantmentManager().getAllEnchantments().stream()
                        .map(CustomEnchant::getKey)
                        .filter(key -> key.toLowerCase().startsWith(args[2].toLowerCase()))
                        .collect(Collectors.toList());
            }
        }


        return completions;
    }

    private boolean handleReload(CommandSender sender) {
        plugin.getConfigManager().reloadConfigs();
        plugin.getEnchantmentManager().loadEnchantments();
        sender.sendMessage("AtheriumEnchants configuration reloaded.");
        return true;
    }

    private boolean handleMenu(CommandSender sender) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }
        Player player = (Player) sender;
        plugin.getGuiManager().openMenu(player, "main");
        return true;
    }

    private boolean handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /ae give <player> <enchant> [level]");
            return true;
        }

        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            sender.sendMessage(ChatColor.RED + "Player not found: " + args[1]);
            return true;
        }

        CustomEnchant enchant = plugin.getEnchantmentManager().getEnchantment(args[2].toLowerCase());
        if (enchant == null) {
            sender.sendMessage(ChatColor.RED + "Enchantment not found: " + args[2]);
            return true;
        }

        int level = 1;
        if (args.length > 3) {
            try {
                level = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Invalid level: " + args[3]);
                return true;
            }
        }

        if (level < 1 || level > enchant.getMaxLevel()) {
            sender.sendMessage(ChatColor.RED + "Level must be between 1 and " + enchant.getMaxLevel());
            return true;
        }

        ItemStack book = createEnchantedBook(enchant, level);
        target.getInventory().addItem(book);
        sender.sendMessage(ChatColor.GREEN + "Gave " + target.getName() + " a " + enchant.getName() + " " + CustomEnchant.toRoman(level) + " book.");
        target.sendMessage(ChatColor.GREEN + "You have received an enchanted book!");
        return true;
    }

    private ItemStack createEnchantedBook(CustomEnchant enchant, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        org.bukkit.inventory.meta.ItemMeta meta = book.getItemMeta();

        if (meta != null) {
            List<String> lore = new ArrayList<>();
            lore.add(enchant.getName() + " " + CustomEnchant.toRoman(level));
            lore.addAll(enchant.getDescription());
            lore.add("");
            lore.add(enchant.getRarityDisplay());
            meta.setLore(lore);
            meta.addEnchant(org.bukkit.enchantments.Enchantment.LURE, 1, true);
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
            book.setItemMeta(meta);
        }
        return book;
    }

    private boolean handleEnchant(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /ae enchant <enchant> [level]");
            return true;
        }

        Player player = (Player) sender;
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage(ChatColor.RED + "You must be holding an item to enchant.");
            return true;
        }

        CustomEnchant enchant = plugin.getEnchantmentManager().getEnchantment(args[1].toLowerCase());
        if (enchant == null) {
            sender.sendMessage(ChatColor.RED + "Enchantment not found: " + args[1]);
            return true;
        }

        if (!enchant.canEnchantItem(item)) {
            sender.sendMessage(ChatColor.RED + "This enchantment cannot be applied to that item.");
            return true;
        }

        int level = 1;
        if (args.length > 2) {
            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + "Invalid level: " + args[2]);
                return true;
            }
        }

        if (level < 1 || level > enchant.getMaxLevel()) {
            sender.sendMessage(ChatColor.RED + "Level must be between 1 and " + enchant.getMaxLevel());
            return true;
        }

        enchant.applyToItem(item, level);
        player.sendMessage(ChatColor.GREEN + "Successfully applied " + enchant.getName() + " " + CustomEnchant.toRoman(level) + " to your item.");
        return true;
    }
}