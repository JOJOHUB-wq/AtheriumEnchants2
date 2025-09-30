package ua.etherium.enchants;

import org.bukkit.Material;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public enum ItemTarget {
    ALL,
    ARMOR,
    BOOTS,
    CHESTPLATES,
    LEGGINGS,
    HELMETS,
    TOOLS,
    SWORDS,
    AXES,
    PICKAXES,
    SHOVELS,
    HOES,
    BOWS,
    CROSSBOWS,
    TRIDENTS;

    private static final Set<Material> SWORD_MATERIALS = new HashSet<>(Arrays.asList(
            Material.WOODEN_SWORD, Material.STONE_SWORD, Material.IRON_SWORD,
            Material.GOLDEN_SWORD, Material.DIAMOND_SWORD, Material.NETHERITE_SWORD));

    private static final Set<Material> PICKAXE_MATERIALS = new HashSet<>(Arrays.asList(
            Material.WOODEN_PICKAXE, Material.STONE_PICKAXE, Material.IRON_PICKAXE,
            Material.GOLDEN_PICKAXE, Material.DIAMOND_PICKAXE, Material.NETHERITE_PICKAXE));

    private static final Set<Material> AXE_MATERIALS = new HashSet<>(Arrays.asList(
            Material.WOODEN_AXE, Material.STONE_AXE, Material.IRON_AXE,
            Material.GOLDEN_AXE, Material.DIAMOND_AXE, Material.NETHERITE_AXE));

    private static final Set<Material> SHOVEL_MATERIALS = new HashSet<>(Arrays.asList(
            Material.WOODEN_SHOVEL, Material.STONE_SHOVEL, Material.IRON_SHOVEL,
            Material.GOLDEN_SHOVEL, Material.DIAMOND_SHOVEL, Material.NETHERITE_SHOVEL));

    private static final Set<Material> HOE_MATERIALS = new HashSet<>(Arrays.asList(
            Material.WOODEN_HOE, Material.STONE_HOE, Material.IRON_HOE,
            Material.GOLDEN_HOE, Material.DIAMOND_HOE, Material.NETHERITE_HOE));

    private static final Set<Material> HELMET_MATERIALS = new HashSet<>(Arrays.asList(
            Material.LEATHER_HELMET, Material.CHAINMAIL_HELMET, Material.IRON_HELMET,
            Material.GOLDEN_HELMET, Material.DIAMOND_HELMET, Material.NETHERITE_HELMET, Material.TURTLE_HELMET));

    private static final Set<Material> CHESTPLATE_MATERIALS = new HashSet<>(Arrays.asList(
            Material.LEATHER_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE, Material.IRON_CHESTPLATE,
            Material.GOLDEN_CHESTPLATE, Material.DIAMOND_CHESTPLATE, Material.NETHERITE_CHESTPLATE, Material.ELYTRA));

    private static final Set<Material> LEGGINGS_MATERIALS = new HashSet<>(Arrays.asList(
            Material.LEATHER_LEGGINGS, Material.CHAINMAIL_LEGGINGS, Material.IRON_LEGGINGS,
            Material.GOLDEN_LEGGINGS, Material.DIAMOND_LEGGINGS, Material.NETHERITE_LEGGINGS));

    private static final Set<Material> BOOTS_MATERIALS = new HashSet<>(Arrays.asList(
            Material.LEATHER_BOOTS, Material.CHAINMAIL_BOOTS, Material.IRON_BOOTS,
            Material.GOLDEN_BOOTS, Material.DIAMOND_BOOTS, Material.NETHERITE_BOOTS));

    public boolean isCompatible(Material material) {
        switch (this) {
            case ALL:
                return true;
            case SWORDS:
                return SWORD_MATERIALS.contains(material);
            case PICKAXES:
                return PICKAXE_MATERIALS.contains(material);
            case AXES:
                return AXE_MATERIALS.contains(material);
            case SHOVELS:
                return SHOVEL_MATERIALS.contains(material);
            case HOES:
                return HOE_MATERIALS.contains(material);
            case BOWS:
                return material == Material.BOW;
            case CROSSBOWS:
                return material == Material.CROSSBOW;
            case TRIDENTS:
                return material == Material.TRIDENT;
            case TOOLS:
                return PICKAXE_MATERIALS.contains(material) || AXE_MATERIALS.contains(material) ||
                       SHOVEL_MATERIALS.contains(material) || HOE_MATERIALS.contains(material);
            case ARMOR:
                return HELMET_MATERIALS.contains(material) || CHESTPLATE_MATERIALS.contains(material) ||
                       LEGGINGS_MATERIALS.contains(material) || BOOTS_MATERIALS.contains(material);
            case HELMETS:
                return HELMET_MATERIALS.contains(material);
            case CHESTPLATES:
                return CHESTPLATE_MATERIALS.contains(material);
            case LEGGINGS:
                return LEGGINGS_MATERIALS.contains(material);
            case BOOTS:
                return BOOTS_MATERIALS.contains(material);
            default:
                return false;
        }
    }

    public static Set<ItemTarget> fromStringList(java.util.List<String> list) {
        return list.stream()
                .map(s -> {
                    try {
                        return ItemTarget.valueOf(s.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        return null;
                    }
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
    }
}