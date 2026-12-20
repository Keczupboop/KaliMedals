package net.kali.kaliMedals.Configs.Data;

import net.kyori.adventure.text.Component;

import java.util.List;

public class MedalsListGui {
    public Component title;

    public InfoSign infoSign;

    public List<String> hasLore;

    public MedalsListGui(Component title, InfoSign infoSign, List<String> hasLore) {
        this.title = title;
        this.infoSign = infoSign;
        this.hasLore = hasLore;
    }
}
