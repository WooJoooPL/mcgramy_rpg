package org.bukkit.scheduler;
public interface BukkitScheduler{BukkitTask runTask(org.bukkit.plugin.Plugin p,Runnable r);BukkitTask runTaskTimer(org.bukkit.plugin.Plugin p,Runnable r,long d,long per);}
