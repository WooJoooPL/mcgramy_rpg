package org.bukkit.entity;
public interface HumanEntity extends LivingEntity{org.bukkit.inventory.PlayerInventory getInventory();org.bukkit.GameMode getGameMode();org.bukkit.World getWorld();org.bukkit.Location getLocation();org.bukkit.inventory.InventoryView getOpenInventory();void closeInventory();void sendMessage(String m);}
