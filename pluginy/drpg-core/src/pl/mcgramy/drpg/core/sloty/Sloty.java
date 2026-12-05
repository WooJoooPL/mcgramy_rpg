package pl.mcgramy.drpg.core.sloty;

import java.util.HashMap;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Blokuje sloty 1-4 hotbara (indeksy 0-3): należą do umiejętności.
 * W slotach leży niewidoczny znacznik, którego nie da się ruszyć,
 * a wybranie slotu 1-4 jest cofane (gracz zostaje na broni).
 */
public final class Sloty implements Listener {

    private static final int ZABLOKOWANE = 4; // sloty 0..3
    private static final int SLOT_BRONI = 4;  // klawisz 5
    private static final int SLOT_DRUGIEJ_REKI = 40;

    private final JavaPlugin plugin;
    private final NamespacedKey klucz;
    private final NamespacedKey staryKlucz; // znaczniki z czasów osobnego pluginu DRPG-Sloty
    private final NamespacedKey model;
    private final boolean pomijajCreative;
    private final boolean zawijanie;
    private final boolean zawijanieWTyl;
    private final boolean drugaReka;
    private final boolean ladunek;

    public Sloty(JavaPlugin plugin) {
        this.plugin = plugin;
        pomijajCreative = plugin.getConfig().getBoolean("sloty.pomijaj-creative", true);
        zawijanieWTyl = plugin.getConfig().getBoolean("sloty.zawijanie-kolkiem-w-tyl", true);
        zawijanie = plugin.getConfig().getBoolean("sloty.zawijanie-kolkiem", true);
        drugaReka = plugin.getConfig().getBoolean("sloty.blokuj-druga-reke", true);
        ladunek = plugin.getConfig().getBoolean("sloty.ladunek-w-drugiej-rece", true);
        klucz = new NamespacedKey(plugin, "znacznik");
        staryKlucz = new NamespacedKey("drpg-sloty", "znacznik");
        model = new NamespacedKey("drpg", "pusty");
    }

    public void wlacz() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::wszyscy, 20L, 100L);
    }

    public void wylacz() {
        for (Player p : plugin.getServer().getOnlinePlayers()) {
            zdejmij(p);
        }
    }

    private org.bukkit.Server getServer() {
        return plugin.getServer();
    }

    private void wszyscy() {
        for (Player p : getServer().getOnlinePlayers()) {
            odswiez(p, p.getGameMode());
        }
    }

    private boolean pomijany(GameMode tryb) {
        return tryb == GameMode.SPECTATOR || (pomijajCreative && tryb == GameMode.CREATIVE);
    }

    private boolean znacznik(ItemStack s) {
        if (s == null || !s.hasItemMeta()) {
            return false;
        }
        var pdc = s.getItemMeta().getPersistentDataContainer();
        return pdc.has(klucz, PersistentDataType.BYTE) || pdc.has(staryKlucz, PersistentDataType.BYTE);
    }

    private ItemStack nowyZnacznik() {
        return nowyZnacznik(Material.PAPER);
    }

    private ItemStack nowyZnacznik(Material material) {
        ItemStack s = new ItemStack(material);
        ItemMeta m = s.getItemMeta();
        m.setItemModel(model);
        m.setHideTooltip(true);
        m.getPersistentDataContainer().set(klucz, PersistentDataType.BYTE, (byte) 1);
        s.setItemMeta(m);
        return s;
    }

    private void odswiez(Player p, GameMode tryb) {
        if (pomijany(tryb)) {
            zdejmij(p);
            return;
        }
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < ZABLOKOWANE; i++) {
            zablokuj(p, inv, i, Material.PAPER);
        }
        if (drugaReka) {
            zablokuj(p, inv, SLOT_DRUGIEJ_REKI, ladunek ? Material.ARROW : Material.PAPER);
        }
        if (inv.getHeldItemSlot() < ZABLOKOWANE) {
            inv.setHeldItemSlot(SLOT_BRONI);
        }
    }

    /** Wstawia znacznik do slotu; przedmiot, który tam leżał, wraca do ekwipunku albo wypada na ziemię. */
    private void zablokuj(Player p, PlayerInventory inv, int i, Material material) {
        ItemStack s = inv.getItem(i);
        if (znacznik(s)) {
            if (s.getType() != material) {
                inv.setItem(i, nowyZnacznik(material));
            }
            return;
        }
        inv.setItem(i, nowyZnacznik(material));
        if (s != null && s.getType() != Material.AIR) {
            HashMap<Integer, ItemStack> reszta = inv.addItem(s);
            for (ItemStack r : reszta.values()) {
                p.getWorld().dropItemNaturally(p.getLocation(), r);
            }
        }
    }

    private void zdejmij(Player p) {
        PlayerInventory inv = p.getInventory();
        for (int i = 0; i < 41; i++) {
            if (znacznik(inv.getItem(i))) {
                inv.setItem(i, null);
            }
        }
    }

    private void zaChwile(Player p) {
        getServer().getScheduler().runTask(plugin, () -> odswiez(p, p.getGameMode()));
    }

    @EventHandler
    public void wejscie(PlayerJoinEvent e) {
        odswiez(e.getPlayer(), e.getPlayer().getGameMode());
    }

    @EventHandler
    public void odrodzenie(PlayerRespawnEvent e) {
        zaChwile(e.getPlayer());
    }

    @EventHandler
    public void tryb(PlayerGameModeChangeEvent e) {
        Player p = e.getPlayer();
        GameMode nowy = e.getNewGameMode();
        getServer().getScheduler().runTask(plugin, () -> odswiez(p, nowy));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void smierc(PlayerDeathEvent e) {
        e.getDrops().removeIf(this::znacznik);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void zmianaSlotu(PlayerItemHeldEvent e) {
        if (pomijany(e.getPlayer().getGameMode())) {
            return;
        }
        if (e.getNewSlot() < ZABLOKOWANE) {
            // miejsce na przyszłe użycie umiejętności pod klawiszem (nowy slot + 1)
            e.setCancelled(true);
            Player p = e.getPlayer();
            if (e.getPreviousSlot() < ZABLOKOWANE) {
                zaChwile(p);
            } else if (zawijanie && e.getPreviousSlot() == 8 && e.getNewSlot() == 0) {
                // kółko myszy w przód z ostatniego slotu: wracamy na pierwszy wolny (broń)
                przestaw(p, SLOT_BRONI);
            } else if (zawijanieWTyl && e.getPreviousSlot() == SLOT_BRONI && e.getNewSlot() == ZABLOKOWANE - 1) {
                // kółko w tył ze slotu broni: ostatni slot. Uwaga: to samo wysyła klawisz 4,
                // więc przy umiejętnościach pod klawiszami trzeba będzie to wyłączyć w configu.
                przestaw(p, 8);
            }
        }
    }

    private void przestaw(Player p, int slot) {
        getServer().getScheduler().runTask(plugin, () -> p.getInventory().setHeldItemSlot(slot));
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void klik(InventoryClickEvent e) {
        int przycisk = e.getHotbarButton();
        boolean klawisz = przycisk >= 0 && przycisk < ZABLOKOWANE
                && e.getWhoClicked() instanceof Player p && !pomijany(p.getGameMode());
        if (klawisz || znacznik(e.getCurrentItem()) || znacznik(e.getCursor())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void wyrzucenie(PlayerDropItemEvent e) {
        if (znacznik(e.getItemDrop().getItemStack())) {
            e.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void zamianaRak(PlayerSwapHandItemsEvent e) {
        boolean blokada = drugaReka && !pomijany(e.getPlayer().getGameMode());
        if (blokada || znacznik(e.getMainHandItem()) || znacznik(e.getOffHandItem())) {
            e.setCancelled(true);
        }
    }

    // Ładunek w drugiej ręce: niewidoczna strzała-znacznik, dzięki której różdżka (łuk) i kostur (kusza)
    // dają się naciągnąć bez strzał w ekwipunku. Ładunek się nie zużywa.
    @EventHandler(priority = EventPriority.HIGH)
    public void strzal(org.bukkit.event.entity.EntityShootBowEvent e) {
        if (ladunek && drugaReka && e.getEntity() instanceof Player p && !pomijany(p.getGameMode())) {
            e.setConsumeItem(false);
            zaChwile(p);
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void ladowanieKuszy(io.papermc.paper.event.entity.EntityLoadCrossbowEvent e) {
        if (ladunek && drugaReka && e.getEntity() instanceof Player p && !pomijany(p.getGameMode())) {
            e.setConsumeItem(false);
            zaChwile(p);
        }
    }
}
