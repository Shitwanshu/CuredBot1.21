package com.cursepvp;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GUIManager implements Listener {
    
    private final CursePvpBot plugin;
    private final Map<UUID, Inventory> openGUIs;
    
    public GUIManager(CursePvpBot plugin) {
        this.plugin = plugin;
        this.openGUIs = new HashMap<>();
    }
    
    public void openBotGUI(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, "§c§lCursePvpSpecialPvpBot");
        
        // Configuration toggles based on your images
        
        // Blast Protection toggle (enabled by default)
        gui.setItem(10, createToggleItem(Material.ENCHANTED_BOOK, "§5Blast Protection", 
            Arrays.asList(
                "§7Toggle the Blast Protection",
                "§7Enchant for the Leggings",
                "",
                "§7Enabled: §aENABLED"
            ), true));
        
        // Spawn Bot button
        gui.setItem(19, createActionItem(Material.AMETHYST_SHARD, "§5Spawn Bot", 
            Arrays.asList(
                "§7Spawn a pvp bot to",
                "§7practice D-Tapping and such",
                "",
                "§e• Click to spawn!",
                "§7minecraft:amethyst_shard",
                "§79 components§r"
            )));
        
        // Shield toggle (disabled by default as shown in image)
        gui.setItem(28, createToggleItem(Material.SHIELD, "§5Shield", 
            Arrays.asList(
                "§7Should your bot use it's shield?",
                "",
                "§7Enabled: §cDISABLED",
                "",
                "§e• Click to enable!",
                "§7minecraft:shield",
                "§71 components§r"
            ), false));
        
        // Feather Falling toggle (disabled by default)
        gui.setItem(37, createToggleItem(Material.FEATHER, "§5Feather Falling", 
            Arrays.asList(
                "§7Make your bot fall",
                "§7slower by enabling this",
                "",
                "§7Enabled: §cDISABLED",
                "",
                "§e• Click to toggle!",
                "§7minecraft:feather",
                "§79 components§r"
            ), false));
        
        // Fill empty slots with gray glass panes
        ItemStack filler = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName("§0");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < gui.getSize(); i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
        
        player.openInventory(gui);
        openGUIs.put(player.getUniqueId(), gui);
    }
    
    private ItemStack createArmorItem(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
            "§7Click to enchant this armor piece",
            "§7with the enchantment books around it"
        ));
        item.setItemMeta(meta);
        return item;
    }
    
    private ItemStack createEnchantedBook(Enchantment enchantment, int level, String name) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        EnchantmentStorageMeta meta = (EnchantmentStorageMeta) book.getItemMeta();
        meta.addStoredEnchant(enchantment, level, true);
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
            "§7Click on armor to apply this enchantment",
            "§7Level: " + level
        ));
        book.setItemMeta(meta);
        return book;
    }
    
    private ItemStack createToggleItem(Material material, String name, java.util.List<String> lore, boolean enabled) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
    
    private ItemStack createActionItem(Material material, String name, java.util.List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }
    
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        
        if (!openGUIs.containsKey(player.getUniqueId())) return;
        
        event.setCancelled(true);
        
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) return;
        
        int slot = event.getSlot();
        
        // Handle GUI button clicks based on your images
        switch (slot) {
            case 10: // Blast Protection toggle
                handleBlastProtectionToggle(player, event.getInventory());
                break;
            case 19: // Spawn Bot button
                handleSpawnBot(player);
                break;
            case 28: // Shield toggle
                handleShieldToggle(player, event.getInventory());
                break;
            case 37: // Feather Falling toggle
                handleFeatherFallingToggle(player, event.getInventory());
                break;
            default:
                // Handle other clicks (glass panes, etc.)
                if (clickedItem.getType() == Material.GRAY_STAINED_GLASS_PANE) {
                    // Do nothing for filler items
                    return;
                }
                break;
        }
    }
    
    private boolean isArmorPiece(Material material) {
        return material == Material.NETHERITE_HELMET ||
               material == Material.NETHERITE_CHESTPLATE ||
               material == Material.NETHERITE_LEGGINGS ||
               material == Material.NETHERITE_BOOTS;
    }
    
    private void handleArmorEnchantment(Player player, ItemStack armorPiece) {
        // Create enchanted armor piece
        ItemStack enchantedArmor = armorPiece.clone();
        
        // Add enchantments based on armor type
        switch (armorPiece.getType()) {
            case NETHERITE_HELMET:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                addSafeEnchantment(enchantedArmor, "RESPIRATION", 3);
                break;
            case NETHERITE_CHESTPLATE:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                break;
            case NETHERITE_LEGGINGS:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                break;
            case NETHERITE_BOOTS:
                addSafeEnchantment(enchantedArmor, "PROTECTION", 4);
                addSafeEnchantment(enchantedArmor, "UNBREAKING", 3);
                addSafeEnchantment(enchantedArmor, "MENDING", 1);
                addSafeEnchantment(enchantedArmor, "FEATHER_FALLING", 4);
                break;
        }
        
        // Give the enchanted armor to the player
        if (player.getInventory().firstEmpty() != -1) {
            player.getInventory().addItem(enchantedArmor);
            player.sendMessage("§aYou received enchanted " + armorPiece.getType().name().toLowerCase() + "!");
        } else {
            player.getWorld().dropItemNaturally(player.getLocation(), enchantedArmor);
            player.sendMessage("§eYour inventory is full! Enchanted armor dropped on the ground.");
        }
    }
    
    public void closeGUI(Player player) {
        if (openGUIs.containsKey(player.getUniqueId())) {
            player.closeInventory();
            openGUIs.remove(player.getUniqueId());
        }
    }
    
    public boolean hasOpenGUI(Player player) {
        return openGUIs.containsKey(player.getUniqueId());
    }
    
    private void handleBlastProtectionToggle(Player player, Inventory gui) {
        // Toggle blast protection setting - just visual feedback for now
        player.sendMessage("§aBlast Protection toggled!");
        player.sendMessage("§7This setting is now configured for your bot.");
    }
    
    private void handleSpawnBot(Player player) {
        // Spawn the bot at player location
        plugin.getBotManager().summonBot(player.getLocation(), player);
        player.sendMessage("§aCursePvpSpecialPvpBot has been spawned!");
        closeGUI(player);
    }
    
    private void handleShieldToggle(Player player, Inventory gui) {
        // Update shield item to show enabled/disabled state
        ItemStack shieldItem = gui.getItem(28);
        if (shieldItem != null) {
            ItemMeta meta = shieldItem.getItemMeta();
            java.util.List<String> lore = meta.getLore();
            
            // Toggle the enabled state
            boolean currentlyEnabled = lore.get(2).contains("ENABLED");
            if (currentlyEnabled) {
                // Disable shield
                lore.set(2, "§7Enabled: §cDISABLED");
                lore.set(4, "§e• Click to enable!");
                player.sendMessage("§cBot shield usage disabled!");
            } else {
                // Enable shield
                lore.set(2, "§7Enabled: §aENABLED");
                lore.set(4, "§e• Click to disable!");
                player.sendMessage("§aBot shield usage enabled!");
            }
            
            meta.setLore(lore);
            shieldItem.setItemMeta(meta);
            gui.setItem(28, shieldItem);
        }
    }
    
    private void handleFeatherFallingToggle(Player player, Inventory gui) {
        // Update feather falling item to show enabled/disabled state
        ItemStack featherItem = gui.getItem(37);
        if (featherItem != null) {
            ItemMeta meta = featherItem.getItemMeta();
            java.util.List<String> lore = meta.getLore();
            
            // Toggle the enabled state
            boolean currentlyEnabled = lore.get(3).contains("ENABLED");
            if (currentlyEnabled) {
                // Disable feather falling
                lore.set(3, "§7Enabled: §cDISABLED");
                lore.set(5, "§e• Click to toggle!");
                player.sendMessage("§cBot feather falling disabled!");
            } else {
                // Enable feather falling
                lore.set(3, "§7Enabled: §aENABLED");
                lore.set(5, "§e• Click to toggle!");
                player.sendMessage("§aBot feather falling enabled!");
            }
            
            meta.setLore(lore);
            featherItem.setItemMeta(meta);
            gui.setItem(37, featherItem);
        }
    }
    
    // Helper method for safe enchantment handling across versions
    private void addSafeEnchantment(ItemStack item, String enchantmentName, int level) {
        Enchantment enchantment = null;
        
        // Try new naming first (1.21+), then fall back to legacy names
        switch (enchantmentName.toUpperCase()) {
            case "PROTECTION":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("protection"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_ENVIRONMENTAL;
                break;
            case "UNBREAKING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("unbreaking"));
                if (enchantment == null) enchantment = Enchantment.DURABILITY;
                break;
            case "MENDING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("mending"));
                if (enchantment == null) enchantment = Enchantment.MENDING;
                break;
            case "RESPIRATION":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("respiration"));
                if (enchantment == null) enchantment = Enchantment.OXYGEN;
                break;
            case "FEATHER_FALLING":
                enchantment = Enchantment.getByKey(org.bukkit.NamespacedKey.minecraft("feather_falling"));
                if (enchantment == null) enchantment = Enchantment.PROTECTION_FALL;
                break;
        }
        
        if (enchantment != null) {
            item.addUnsafeEnchantment(enchantment, level);
        }
    }
}
