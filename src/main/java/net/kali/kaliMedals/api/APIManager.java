package net.kali.kaliMedals.api;

import net.kali.kaliMedals.CMD.MedalsCMD;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.Medals.MedalsManager;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class APIManager implements KaliMedalsAPI {
    private KaliMedals plugin;
    private MedalsManager medalsManager;

    public APIManager(KaliMedals plugin, MedalsManager medalsManager) {
        this.plugin = plugin;
        this.medalsManager = medalsManager;
    }

    @Override
    public void addMedal(OfflinePlayer player, Medal medal, boolean visual) {
        if (player.isOnline())
            if (visual)
                MedalsCMD.visual(player.getPlayer(), medal);


        medalsManager.addMedal(player, medal);
    }

    @Override
    public void removeMedal(OfflinePlayer player, Medal medal) {
        medalsManager.removeMedal(player, medal);
    }

    @Override
    public Map<String, Medal> getMedals() {
        return plugin.getMedals();
    }

    @Override
    public CompletableFuture<List<UUID>> getPlayersWithMedal(String medalID) {
        return plugin.getDatabaseManager().getPlayersWithMedal(medalID);
    }
}
