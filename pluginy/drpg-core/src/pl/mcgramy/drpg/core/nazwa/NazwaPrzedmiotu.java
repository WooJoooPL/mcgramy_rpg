package pl.mcgramy.drpg.core.nazwa;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Nazwa trzymanego przedmiotu nad HUD-em. Napis z gry wypada pod naszym panelem (zasłania go listwa HUD-u),
 * więc po zmianie slotu wysyłamy nazwę na pasek akcji, który leży tuż nad panelem.
 */
public final class NazwaPrzedmiotu implements Listener {

    private final JavaPlugin plugin;

    public NazwaPrzedmiotu(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void wlacz() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void zmianaSlotu(PlayerItemHeldEvent e) {
        Player p = e.getPlayer();
        // tick później: wtedy wybrany slot jest już ostateczny (także po cofnięciu przez moduł slotów)
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            try {
                ItemStack it = p.getInventory().getItemInMainHand();
                if (it != null && !it.isEmpty()) {
                    p.sendActionBar(it.effectiveName());
                }
            } catch (LinkageError blad) {
                // starsze API bez effectiveName: po prostu nic nie pokazujemy
            }
        });
    }
}
