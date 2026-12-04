package pl.mcgramy.drpg.core;

import org.bukkit.plugin.java.JavaPlugin;
import pl.mcgramy.drpg.core.sloty.Sloty;

/** Rdzeń trybu DungeonsRPG. Moduły: sloty (blokada slotów 1-4 hotbara). */
public final class DrpgCore extends JavaPlugin {

    private Sloty sloty;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (getConfig().getBoolean("sloty.wlaczone", true)) {
            sloty = new Sloty(this);
            sloty.wlacz();
        }
    }

    @Override
    public void onDisable() {
        if (sloty != null) {
            sloty.wylacz();
        }
    }
}
