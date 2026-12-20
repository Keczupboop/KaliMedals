package net.kali.kaliMedals.Configs.Data;

import net.kyori.adventure.text.Component;

import java.util.List;

public class MedalsPreviewGui {
    public String title;

    public InfoSign infoSign;

    public MedalsPreviewGui(String title, InfoSign infoSign) {
        this.title = title;
        this.infoSign = infoSign;
    }
}
