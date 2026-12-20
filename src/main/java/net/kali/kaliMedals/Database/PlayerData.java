package net.kali.kaliMedals.Database;

import org.bukkit.Bukkit;

public class PlayerData {
    public String id1;
    public String id2;

    public PlayerData(String id1, String id2) {
        if (id1 == null || id2 == null) {
            Bukkit.getLogger().severe("Taki błąd nie powinien wystąpić. Wyślij mi to na dc. Error in PlayerData");
        }

        this.id1 = id1;
        this.id2 = id2;
    }
}
