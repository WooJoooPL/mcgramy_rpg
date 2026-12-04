package pl.mcgramy.drpg.proxy;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerConnectedEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;

/**
 * Zdejmuje paczkę zasobów trybu DungeonsRPG, gdy gracz przechodzi z niego na inny serwer.
 * Serwer trybu rozpoznajemy po nazwie z velocity.toml: domyślnie zawiera "rpg" lub "dungeon",
 * własne fragmenty nazw można wpisać (po jednym w linii) do plugins/drpg-proxy/serwery-trybu.txt.
 */
@Plugin(id = "drpg-proxy", name = "DRPG-Proxy", version = "0.1.0", authors = {"mcgramy.pl"})
public final class DrpgProxy {

    private final Logger log;
    private final List<String> fragmenty = new ArrayList<>();

    @Inject
    public DrpgProxy(ProxyServer proxy, Logger log) {
        this.log = log;
        Path plik = Path.of("plugins", "drpg-proxy", "serwery-trybu.txt");
        try {
            if (Files.exists(plik)) {
                for (String l : Files.readAllLines(plik)) {
                    l = l.trim().toLowerCase(Locale.ROOT);
                    if (!l.isEmpty() && !l.startsWith("#")) {
                        fragmenty.add(l);
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Nie udalo sie wczytac " + plik + ": " + e);
        }
        if (fragmenty.isEmpty()) {
            fragmenty.add("rpg");
            fragmenty.add("dungeon");
        }
        log.info("DRPG-Proxy: paczka trybu bedzie zdejmowana przy wyjsciu z serwerow o nazwie zawierajacej " + fragmenty);
    }

    private boolean tryb(RegisteredServer s) {
        String n = s.getServerInfo().getName().toLowerCase(Locale.ROOT);
        for (String f : fragmenty) {
            if (n.contains(f)) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public void przejscie(ServerConnectedEvent e) {
        Optional<RegisteredServer> skad = e.getPreviousServer();
        if (skad.isEmpty() || !tryb(skad.get()) || tryb(e.getServer())) {
            return;
        }
        try {
            e.getPlayer().clearResourcePacks();
        } catch (Throwable t) {
            log.warn("Nie udalo sie zdjac paczki zasobow: " + t);
        }
    }
}
