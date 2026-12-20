package net.kali.kaliMedals.Configs.Data;

import net.kyori.adventure.text.Component;

import java.util.List;

public class MedalsEquipGui {
    public Component title;

    public InfoSign infoSign;

    public List<String> equipLore;
    public List<String> unequipLore;

    public int equipCooldown;

    public MedalsEquipGui(Component title, InfoSign infoSign,
                          List<String> equipLore, List<String> unequipLore,
                          int equipCooldown) {
        this.title = title;
        this.infoSign = infoSign;
        this.equipLore = equipLore;
        this.unequipLore = unequipLore;
        this.equipCooldown = equipCooldown;
    }
}
