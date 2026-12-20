package net.kali.kaliMedals.api;

import net.kali.kaliMedals.Medals.Medal;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface KaliMedalsAPI {
    /**
     * Adding selected medal to player's medals list
     */
    void addMedal(OfflinePlayer player, Medal medal);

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
    List<UUID> getPlayersWithMedal(String medalID);
}
