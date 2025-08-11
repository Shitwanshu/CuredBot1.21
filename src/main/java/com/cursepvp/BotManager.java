package com.cursepvp;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.util.EulerAngle;

import java.util.*;

public class BotManager implements Listener {
    
    private final CursePvpBot plugin;
    private final Map<UUID, PvPBot> activeBots;
    private final Random random;
    
    public BotManager(CursePvpBot plugin) {
        this.plugin = plugin;
        this.activeBots = new HashMap<>();
        this.random = new Random();
    }
    
    public void summonBot(Location location, Player summoner) {
        // Create ArmorStand as NPC bot that looks like a player
        ArmorStand bot = (ArmorStand) location.getWorld().spawnEntity(location, EntityType.ARMOR_STAND);
        
        // Configure the bot
        setupBot(bot, summoner);
        
        // Create PvPBot wrapper
        PvPBot pvpBot = new PvPBot(bot, summoner, location);
        activeBots.put(bot.getUniqueId(), pvpBot);
        
        // Start bot AI
        startBotAI(pvpBot);
    }
    
    private void setupBot(ArmorStand bot, Player summoner) {
        // Set custom name
        bot.setCustomName("§c§lCursePvpSpecialPvpBot");
        bot.setCustomNameVisible(true);
        
        // Configure ArmorStand to look like a player
        bot.setVisible(true);
        bot.setBasePlate(false);
        bot.setArms(true);
        bot.setSmall(false);
        
        // Set poses to look more natural
        bot.setHeadPose(new EulerAngle(0, 0, 0));
        bot.setBodyPose(new EulerAngle(0, 0, 0));
        bot.setLeftArmPose(new EulerAngle(-0.1, 0, -0.1));
        bot.setRightArmPose(new EulerAngle(-0.1, 0, 0.1));
        bot.setLeftLegPose(new EulerAngle(0, 0, -0.05));
        bot.setRightLegPose(new EulerAngle(0, 0, 0.05));
        
        // Make it invulnerable to certain damage types but still hittable
        bot.setInvulnerable(false); // Allow damage
        
        // Equip the bot with armor and weapons
        equipBot(bot);
        
        // Set bot to be persistent
        bot.setPersistent(true);
        bot.setRemoveWhenFarAway(false);
    }
    
    private void equipBot(ArmorStand bot) {
        // Create totem of undying for both hands
        ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
        ItemMeta totemMeta = totem.getItemMeta();
        totemMeta.setDisplayName("§6§lInfinite Totem");
        totemMeta.setLore(Arrays.asList("§7This totem never runs out!"));
        totem.setItemMeta(totemMeta);
        
        // Set equipment
        bot.setItemInHand(totem);
        bot.setItemInHand(totem); // ArmorStands don't have offhand in older versions
        
        // Give bot full red-colored leather armor with netherite stats
        ItemStack helmet = createRedArmor(Material.LEATHER_HELMET, "§c§lCursePvp Helmet");
        ItemStack chestplate = createRedArmor(Material.LEATHER_CHESTPLATE, "§c§lCursePvp Chestplate");
        ItemStack leggings = createRedArmor(Material.LEATHER_LEGGINGS, "§c§lCursePvp Leggings");
        ItemStack boots = createRedArmor(Material.LEATHER_BOOTS, "§c§lCursePvp Boots");
        
        // Add enchantments to armor - compatible with both old and new versions
        addSafeEnchantment(helmet, "PROTECTION", 4);
        addSafeEnchantment(helmet, "BLAST_PROTECTION", 4);
        addSafeEnchantment(helmet, "UNBREAKING", 3);
        addSafeEnchantment(helmet, "MENDING", 1);
        
        addSafeEnchantment(chestplate, "PROTECTION", 4);
        addSafeEnchantment(chestplate, "BLAST_PROTECTION", 4);
        addSafeEnchantment(chestplate, "UNBREAKING", 3);
        addSafeEnchantment(chestplate, "MENDING", 1);
        
        addSafeEnchantment(leggings, "PROTECTION", 4);
        addSafeEnchantment(leggings, "BLAST_PROTECTION", 4);
        addSafeEnchantment(leggings, "UNBREAKING", 3);
        addSafeEnchantment(leggings, "MENDING", 1);
        
        addSafeEnchantment(boots, "PROTECTION", 4);
        addSafeEnchantment(boots, "BLAST_PROTECTION", 4);
        addSafeEnchantment(boots, "UNBREAKING", 3);
        addSafeEnchantment(boots, "FEATHER_FALLING", 4);
        addSafeEnchantment(boots, "MENDING", 1);
        
        bot.setHelmet(helmet);
        bot.setChestplate(chestplate);
        bot.setLeggings(leggings);
        bot.setBoots(boots);
        
        // ArmorStands don't drop equipment by default
    }
    
    private void startBotAI(PvPBot pvpBot) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (pvpBot.getBot().isDead() || !pvpBot.getBot().isValid()) {
                    activeBots.remove(pvpBot.getBot().getUniqueId());
                    this.cancel();
                    return;
                }
                
                // Bot AI logic
                runBotAI(pvpBot);
                
                // Check if players are too far away
                checkPlayersDistance(pvpBot);
            }
        }.runTaskTimer(plugin, 0L, 10L); // Run every 0.5 seconds
    }
    
    private void runBotAI(PvPBot pvpBot) {
        ArmorStand bot = pvpBot.getBot();
        Location botLocation = bot.getLocation();
        
        // Find nearby players to detect when to show shield
        Player target = findNearestPlayer(botLocation, 20.0);
        
        if (target != null) {
            // Shield logic - show shield when being attacked
            if (pvpBot.isBeingAttacked()) {
                giveShieldToBot(bot);
                // Make NPC react by changing pose slightly
                bot.setRightArmPose(new EulerAngle(-0.5, 0.3, 0.1)); // Shield pose
            } else {
                // Reset to normal pose
                bot.setRightArmPose(new EulerAngle(-0.1, 0, 0.1));
            }
        }
    }
    
    private Player findNearestPlayer(Location location, double range) {
        Player nearest = null;
        double nearestDistance = range;
        
        for (Player player : location.getWorld().getPlayers()) {
            if (player.getGameMode() == org.bukkit.GameMode.CREATIVE || 
                player.getGameMode() == org.bukkit.GameMode.SPECTATOR) {
                continue;
            }
            
            double distance = player.getLocation().distance(location);
            if (distance < nearestDistance) {
                nearest = player;
                nearestDistance = distance;
            }
        }
        
        return nearest;
    }
    
    private void useBotAbility(PvPBot pvpBot, Player target) {
        Zombie bot = pvpBot.getBot();
        
        // Random ability selection
        int ability = random.nextInt(3);
        
        switch (ability) {
            case 0:
                // Regeneration
                bot.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 60, 1));
                break;
            case 1:
                // Speed boost
                bot.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 40, 1));
                break;
            case 2:
                // Strength boost
                bot.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, 40, 0));
                break;
        }
    }
    
    private void giveShieldToBot(ArmorStand bot) {
        ItemStack shield = new ItemStack(Material.SHIELD);
        
        // Create shield with custom name
        ItemMeta shieldMeta = shield.getItemMeta();
        shieldMeta.setDisplayName("§b§lDefensive Shield");
        shieldMeta.setLore(Arrays.asList("§7Bot is defending!"));
        shield.setItemMeta(shieldMeta);
        
        bot.setItemInHand(shield);
        
        // Remove shield after a short time
        new BukkitRunnable() {
            @Override
            public void run() {
                if (bot.isValid()) {
                    ItemStack totem = new ItemStack(Material.TOTEM_OF_UNDYING);
                    ItemMeta totemMeta = totem.getItemMeta();
                    totemMeta.setDisplayName("§6§lInfinite Totem");
                    totem.setItemMeta(totemMeta);
                    bot.setItemInHand(totem);
                }
            }
        }.runTaskLater(plugin, 60L); // 3 seconds
    }
    
    private void checkPlayersDistance(PvPBot pvpBot) {
        // Bot will NEVER despawn due to distance!
        // Only check if summoner is still online
        Player summoner = pvpBot.getSummoner();
        
        if (summoner == null || !summoner.isOnline()) {
            // Only remove bot if player is completely offline
            removeBot(pvpBot.getBot().getUniqueId());
        }
        // No distance check - bot stays forever!
    }
    
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof ArmorStand)) return;
        
        ArmorStand bot = (ArmorStand) event.getEntity();
        if (!activeBots.containsKey(bot.getUniqueId())) return;
        
        PvPBot pvpBot = activeBots.get(bot.getUniqueId());
        pvpBot.setBeingAttacked(true);
        
        // Show message and effects when hit
        if (event.getDamager() instanceof Player) {
            Player attacker = (Player) event.getDamager();
            attacker.sendMessage("§eCursePvpSpecialPvpBot activated shield!");
        }
        
        // Reset attack status after a short time
        new BukkitRunnable() {
            @Override
            public void run() {
                pvpBot.setBeingAttacked(false);
            }
        }.runTaskLater(plugin, 40L); // 2 seconds
        
        // Play totem effect (ArmorStands don't have health, so just visual effect)
        bot.getWorld().spawnParticle(org.bukkit.Particle.TOTEM, bot.getLocation(), 10);
        bot.getWorld().spawnParticle(org.bukkit.Particle.HEART, bot.getLocation().add(0, 1, 0), 5);
        
        // Cancel damage to ArmorStand so it doesn't break
        event.setCancelled(true);
    }
    
    public boolean shouldCloseGUI(Player player) {
        // Find nearest bot to the player
        double minDistance = Double.MAX_VALUE;
        
        for (PvPBot pvpBot : activeBots.values()) {
            if (!pvpBot.getBot().isValid()) continue;
            
            double distance = player.getLocation().distance(pvpBot.getBot().getLocation());
            if (distance < minDistance) {
                minDistance = distance;
            }
        }
        
        return minDistance > 25.0; // Close GUI if more than 25 blocks away from nearest bot
    }
    
    public void removeBot(UUID botId) {
        PvPBot pvpBot = activeBots.remove(botId);
        if (pvpBot != null && pvpBot.getBot().isValid()) {
            pvpBot.getBot().remove();
        }
    }
    
    public void removeAllBots() {
        for (PvPBot pvpBot : activeBots.values()) {
            if (pvpBot.getBot().isValid()) {
                pvpBot.getBot().remove();
            }
        }
        activeBots.clear();
    }
    
    // Inner class to represent a PvP bot
    private static class PvPBot {
        private final Zombie bot;
        private final Player summoner;
        private final Location spawnLocation;
        private boolean beingAttacked = false;
        
        public PvPBot(Zombie bot, Player summoner, Location spawnLocation) {
            this.bot = bot;
            this.summoner = summoner;
            this.spawnLocation = spawnLocation.clone();
        }
        
        public Zombie getBot() { return bot; }
        public Player getSummoner() { return summoner; }
        public Location getSpawnLocation() { return spawnLocation; }
        public boolean isBeingAttacked() { return beingAttacked; }
        public void setBeingAttacked(boolean beingAttacked) { this.beingAttacked = beingAttacked; }
    }
    
    // Helper method to create red-colored leather armor
    private ItemStack createRedArmor(Material armorType, String displayName) {
        ItemStack armor = new ItemStack(armorType);
        
        // Color the leather armor red (if possible)
        if (armor.getItemMeta() instanceof org.bukkit.inventory.meta.LeatherArmorMeta) {
            org.bukkit.inventory.meta.LeatherArmorMeta leatherMeta = (org.bukkit.inventory.meta.LeatherArmorMeta) armor.getItemMeta();
            leatherMeta.setColor(org.bukkit.Color.RED);
            leatherMeta.setDisplayName(displayName);
            leatherMeta.setLore(Arrays.asList(
                "§7Special CursePvpSpecialPvpBot armor",
                "§7Provides netherite-level protection",
                "§cRed colored for intimidation"
            ));
            armor.setItemMeta(leatherMeta);
        } else {
            // Fallback for non-leather armor
            ItemMeta meta = armor.getItemMeta();
            meta.setDisplayName(displayName);
            meta.setLore(Arrays.asList(
                "§7Special CursePvpSpecialPvpBot armor",
                "§7Provides maximum protection"
            ));
            armor.setItemMeta(meta);
        }
        
        return armor;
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
