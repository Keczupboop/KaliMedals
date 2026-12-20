package net.kali.kaliMedals.Medals;

import net.kyori.adventure.text.Component;

import java.util.List;

public class Medal {
    //GUI
    public String id;

    //MEQ - medalsEquip
    public Component nameMEQ;
    public List<String> loreMEQ;

    //ML - medalsList
    public Component nameML;
    public List<String> loreML;

    //MP - medalsPreview
    public Component nameMP;
    public List<String> loreMP;

    public String permission;
    public int order;

    public String texture;

    //Placeholder
    public String hover;
    public String symbol;

    //Visual
    public Component actionBar;

    public Medal(String id, Component nameMEQ, List<String> loreMEQ, Component nameML,
                 List<String> loreML, Component nameMP, List<String> loreMP,
                 String permission, int order,
                 String texture, String hover, String symbol, Component actionBar) {
        this.nameMEQ = nameMEQ;
        this.loreMEQ = loreMEQ;
        this.nameML = nameML;
        this.loreML = loreML;
        this.nameMP = nameMP;
        this.loreMP = loreMP;
        this.id = id;
        this.permission = permission;
        this.order = order;
        this.texture = texture;
        this.hover = hover;
        this.symbol = symbol;
        this.actionBar = actionBar;
    }
}
