package at.gaderman.serverFest.fests.game.implementations.tournament.pvp;

import at.gaderman.serverFest.utils.ItemUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.List;

public enum PVPKit {
    BASIC_SWORD(Material.DIAMOND_SWORD, Component.text("Basic Sword", NamedTextColor.AQUA),
            List.of(Component.text("Just a regular sword"))),

    SHIELD_PVP(Material.SHIELD, Component.text("Shield PVP", NamedTextColor.YELLOW),
            List.of(Component.text("Fighting with axe and shield"))),

    UHC(Material.GOLDEN_APPLE, Component.text("UHC", NamedTextColor.GOLD),
            List.of(Component.text("Good old UHC, gaps, lava and enchants"))),

    SURVIVAL(Material.IRON_CHESTPLATE, Component.text("Survival", NamedTextColor.GREEN),
            List.of(Component.text("Mixed early/mid game modern survival pvp")));

    private final Material icon;
    private final Component displayName;
    private final List<Component> description;

    PVPKit(Material icon, Component displayName, List<Component> description) {
        this.icon = icon;
        this.displayName = displayName;
        this.description = description;
    }

    public Material icon() {
        return icon;
    }

    public Component displayName() {
        return displayName;
    }

    public List<Component> description() {
        return ItemUtils.applyDefaultLoreStyle(description);
    }

    public int battleDuration(){
        return switch (this){
            case UHC -> 60;
            default -> 30;
        } * 20;
    }

    public boolean hasRegeneration(){
        return this != UHC;
    }

    public void equipPlayer(Player player) {
        PlayerInventory inventory = player.getInventory();

        switch (this) {
            case BASIC_SWORD -> {
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                sword.addEnchantment(Enchantment.SHARPNESS, 2);
                inventory.setItem(0, sword);

                inventory.setHelmet(ItemStack.of(Material.DIAMOND_HELMET));
                inventory.setChestplate(ItemStack.of(Material.DIAMOND_CHESTPLATE));
                inventory.setLeggings(ItemStack.of(Material.DIAMOND_LEGGINGS));
                inventory.setBoots(ItemStack.of(Material.DIAMOND_BOOTS));
            }
            case SHIELD_PVP -> {
                ItemStack axe = new ItemStack(Material.DIAMOND_AXE);
                inventory.setItem(0, axe);
                inventory.setItemInOffHand(ItemStack.of(Material.SHIELD));

                inventory.setHelmet(ItemStack.of(Material.DIAMOND_HELMET));
                inventory.setChestplate(ItemStack.of(Material.DIAMOND_CHESTPLATE));
                inventory.setLeggings(ItemStack.of(Material.DIAMOND_LEGGINGS));
                inventory.setBoots(ItemStack.of(Material.DIAMOND_BOOTS));
            }
            case UHC -> {
                ItemStack sword = new ItemStack(Material.DIAMOND_SWORD);
                sword.addEnchantment(Enchantment.SHARPNESS, 4);
                inventory.setItem(0, sword);

                ItemStack bow = new ItemStack(Material.BOW);
                bow.addEnchantment(Enchantment.POWER, 1);
                inventory.setItem(1, bow);
                inventory.setItem(8, ItemStack.of(Material.ARROW, 8));

                inventory.setItem(2, ItemStack.of(Material.GOLDEN_APPLE, 3));
                inventory.setItem(3, ItemStack.of(Material.WATER_BUCKET));
                inventory.setItem(4, ItemStack.of(Material.LAVA_BUCKET));

                inventory.setHelmet(withEnchant(ItemStack.of(Material.DIAMOND_HELMET), Enchantment.PROTECTION, 3));
                inventory.setChestplate(withEnchant(ItemStack.of(Material.DIAMOND_CHESTPLATE), Enchantment.PROTECTION, 3));
                inventory.setLeggings(withEnchant(ItemStack.of(Material.DIAMOND_LEGGINGS), Enchantment.PROTECTION, 2));
                inventory.setBoots(withEnchant(ItemStack.of(Material.DIAMOND_BOOTS), Enchantment.PROTECTION, 3));
            }
            case SURVIVAL -> {
                inventory.setItem(0, ItemStack.of(Material.DIAMOND_SWORD));
                inventory.setItem(1, withEnchant(ItemStack.of(Material.CROSSBOW), Enchantment.QUICK_CHARGE, 2));

                if(Material.getMaterial("STONE_SPEAR") != null)
                    inventory.setItem(2, withEnchant(ItemStack.of(Material.STONE_SPEAR), Enchantment.LUNGE, 3));
                else
                    inventory.setItem(2, ItemStack.of(Material.WIND_CHARGE, 4));

                inventory.setItem(7, ItemStack.of(Material.ARROW, 8));
                inventory.setItem(8, ItemStack.of(Material.COOKED_CHICKEN, 8));

                inventory.setHelmet(withEnchant(ItemStack.of(Material.GOLDEN_HELMET), Enchantment.PROTECTION, 2));
                inventory.setChestplate(ItemStack.of(Material.IRON_CHESTPLATE));
                inventory.setLeggings(ItemStack.of(Material.CHAINMAIL_LEGGINGS));
                inventory.setBoots(ItemStack.of(Material.DIAMOND_BOOTS));
            }
        }
    }

    private ItemStack withEnchant(ItemStack item, Enchantment enchant, int level) {
        item.addEnchantment(enchant, level);
        return item;
    }
}
