package pl.mcgramy.drpg.core;

import org.bukkit.plugin.java.JavaPlugin;
import pl.mcgramy.drpg.core.menu.MenuEkwipunku;
import pl.mcgramy.drpg.core.nazwa.NazwaPrzedmiotu;
import pl.mcgramy.drpg.core.sloty.Sloty;

/** Rdzeń trybu DungeonsRPG. Moduły: sloty (blokada slotów 1-4 hotbara), menu ekwipunku (ikony w slotach wytwarzania). */
public final class DrpgCore extends JavaPlugin {

    private Sloty sloty;
    private MenuEkwipunku menu;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getConfig().getBoolean("sloty.wlaczone", true)) {
            sloty = new Sloty(this);
            sloty.wlacz();
        }
        if (getConfig().getBoolean("menu-ekwipunku.wlaczone", true)) {
            menu = new MenuEkwipunku(this);
            menu.wlacz();
        }
        if (getConfig().getBoolean("nazwa-przedmiotu.wlaczone", true)) {
            new NazwaPrzedmiotu(this).wlacz();
        }
    }

    @Override
    public void onDisable() {
        if (sloty != null) {
            sloty.wylacz();
        }
        if (menu != null) {
            menu.wylacz();
        }
    }
}
