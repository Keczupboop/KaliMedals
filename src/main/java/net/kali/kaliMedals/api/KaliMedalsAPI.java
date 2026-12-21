package net.kali.kaliMedals.api;

import net.kali.kaliMedals.Medals.Medal;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface KaliMedalsAPI {
    /**
     * Adding selected medal to player's medals list
     *
     * Third argument (boolean) is about visual. If true visual will play
     * and player will receive sfx, title etc.
     */
    void addMedal(OfflinePlayer player, Medal medal, boolean visual);

    /**
     * Removing selected medal from player's medals list
     */
    void removeMedal(OfflinePlayer player, Medal medal);

    /**
     * Getting all available medals
     */
    Map<String, Medal> getMedals();

    /**
     * Getting medal by its ID
     */
    default Medal getMedal(String id) {
        return getMedals().get(id);
    }

    /**
     * Getting all players that have medal specified in first parameter
     */
    CompletableFuture<List<UUID>> getPlayersWithMedal(String medalID);
}
