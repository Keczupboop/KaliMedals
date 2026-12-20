package net.kali.kaliMedals.Configs.Data;

import net.kyori.adventure.text.Component;

import java.util.List;

public class InfoSign {
    public Component displayName;
    public List<String> lore;

    public InfoSign(Component displayName, List<String> lore) {
        this.displayName = displayName;
        this.lore = lore;
    }
}
