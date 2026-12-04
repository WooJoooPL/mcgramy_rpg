package org.bukkit.inventory;
public interface Inventory{ItemStack getItem(int i);void setItem(int i,ItemStack s);org.bukkit.event.inventory.InventoryType getType();java.util.HashMap<Integer,ItemStack> addItem(ItemStack... s);}
