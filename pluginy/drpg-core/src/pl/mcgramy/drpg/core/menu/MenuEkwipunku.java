package pl.mcgramy.drpg.core.menu;

import java.util.List;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Ikony menu w slotach wytwarzania ekwipunku gracza (na serwerze nie ma wytwarzania):
 * siatka 2x2 = Biżuteria, Umiejętności, Zadania, Alchemia; slot wyniku = Postać.
 * Kliknięcie ikony uruchamia komendę z configu (jako gracz).
 */
public final class MenuEkwipunku implements Listener {

    private static final String ZLOTY = "§x§F§F§D§5§4§A";
    private static final String SZARY = "§x§8§C§8§C§8§C";
    private static final String TEKST = "§x§D§6§D§6§D§6";

    // kolejność: slot wyniku (0), potem siatka 1..4
    private static final String[] ID = {"postac", "bizuteria", "umiejetnosci", "zadania", "alchemia"};
    private static final String[] NAZWA = {"Postać", "Biżuteria", "Umiejętności", "Zadania", "Alchemia"};
    private static final String[] OPIS = {
        "Statystyki i rozwój postaci",
        "Kolczyki, naszyjnik, pas i pierścienie",
        "Ustawianie i ulepszanie umiejętności",
        "Dziennik zadań",
        "Kamienie alchemii i ich ulepszanie",
    };

    private final JavaPlugin plugin;
    private final NamespacedKey klucz;
    private final ItemStack[] ikony = new ItemStack[ID.length];
    private final String[] komendy = new String[ID.length];
    private boolean dziala = true;

    public MenuEkwipunku(JavaPlugin plugin) {
        this.plugin = plugin;
        klucz = new NamespacedKey(plugin, "menu");
        for (int i = 0; i < ID.length; i++) {
            komendy[i] = plugin.getConfig().getString("menu-ekwipunku.komendy." + ID[i], "");
            ItemStack s = new ItemStack(Material.PAPER);
            ItemMeta m = s.getItemMeta();
            m.setItemModel(new NamespacedKey("drpg", "menu_" + ID[i]));
            m.setDisplayName(ZLOTY + NAZWA[i]);
            m.setLore(List.of(SZARY + OPIS[i]));
            m.getPersistentDataContainer().set(klucz, PersistentDataType.BYTE, (byte) i);
            s.setItemMeta(m);
            ikony[i] = s;
        }
    }

    public void wlacz() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::wszyscy, 20L, 40L);
    }

    public void wylacz() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            bezpiecznie(() -> wyczysc(p));
        }
    }

    /** Błąd niezgodności API wyłącza tylko ten moduł, zamiast sypać wyjątkami co chwilę. */
    private void bezpiecznie(Runnable r) {
        if (!dziala) {
            return;
        }
        try {
            r.run();
        } catch (LinkageError | RuntimeException e) {
            dziala = false;
            plugin.getLogger().severe("Menu ekwipunku wylaczone po bledzie: " + e);
        }
    }

    private int ktora(ItemStack s) {
        if (s == null || !s.hasItemMeta()) {
            return -1;
        }
        Byte b = s.getItemMeta().getPersistentDataContainer().get(klucz, PersistentDataType.BYTE);
        return b == null ? -1 : b;
    }

    private Inventory siatka(HumanEntity p) {
        Inventory top = p.getOpenInventory().getTopInventory();
        return top.getType() == InventoryType.CRAFTING ? top : null;
    }

    private void wszyscy() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            bezpiecznie(() -> ustaw(p));
        }
    }

    private void ustaw(Player p) {
        GameMode t = p.getGameMode();
        if (t == GameMode.CREATIVE || t == GameMode.SPECTATOR) {
            wyczysc(p);
            return;
        }
        Inventory top = siatka(p);
        if (top == null) {
            return;
        }
        for (int i = 1; i < ID.length; i++) {
            if (ktora(top.getItem(i)) != i) {
                top.setItem(i, ikony[i].clone());
            }
        }
        if (ktora(top.getItem(0)) != 0) {
            top.setItem(0, ikony[0].clone());
        }
        // ikona nie ma prawa leżeć w zwykłym ekwipunku
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 41; i++) {
            if (ktora(inv.getItem(i)) >= 0) {
                inv.setItem(i, null);
            }
        }
    }

    private void wyczysc(HumanEntity p) {
        Inventory top = siatka(p);
        if (top == null) {
            return;
        }
        for (int i = 0; i < ID.length; i++) {
            if (ktora(top.getItem(i)) >= 0) {
                top.setItem(i, null);
            }
        }
    }

    private void zaChwile(Player p) {
        plugin.getServer().getScheduler().runTask(plugin, () -> bezpiecznie(() -> ustaw(p)));
    }

    @EventHandler
    public void wejscie(PlayerJoinEvent e) {
        zaChwile(e.getPlayer());
    }

    @EventHandler
    public void odrodzenie(PlayerRespawnEvent e) {
        zaChwile(e.getPlayer());
    }

    @EventHandler
    public void wyjscie(PlayerQuitEvent e) {
        bezpiecznie(() -> wyczysc(e.getPlayer()));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void smierc(PlayerDeathEvent e) {
        e.getDrops().removeIf(s -> ktora(s) >= 0);
    }

    /** Zamknięcie ekwipunku oddaje graczowi zawartość siatki: czyścimy ją wcześniej. */
    @EventHandler(priority = EventPriority.LOWEST)
    public void zamkniecie(InventoryCloseEvent e) {
        if (e.getInventory().getType() != InventoryType.CRAFTING) {
            return;
        }
        HumanEntity h = e.getPlayer();
        bezpiecznie(() -> wyczysc(h));
        if (h instanceof Player p) {
            zaChwile(p);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void klik(InventoryClickEvent e) {
        int i = ktora(e.getCurrentItem());
        if (i < 0 && ktora(e.getCursor()) < 0) {
            return;
        }
        e.setCancelled(true);
        if (i < 0 || !(e.getWhoClicked() instanceof Player p)) {
            return;
        }
        String k = komendy[i];
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (k == null || k.isEmpty()) {
                p.sendMessage(ZLOTY + NAZWA[i] + " " + TEKST + "będzie dostępna wkrótce");
            } else {
                p.closeInventory();
                p.performCommand(k);
            }
        });
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void wyrzucenie(PlayerDropItemEvent e) {
        if (ktora(e.getItemDrop().getItemStack()) >= 0) {
            e.getItemDrop().remove();
        }
    }
}
