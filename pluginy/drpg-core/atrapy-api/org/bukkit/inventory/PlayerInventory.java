package org.bukkit.inventory;
public interface PlayerInventory extends Inventory{int getHeldItemSlot();ItemStack getItemInMainHand();void setHeldItemSlot(int i);}
