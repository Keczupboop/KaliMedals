package net.kali.kaliMedals.Configs;

import net.kali.kaliMedals.Configs.Data.*;
import net.kali.kaliMedals.Database.DatabaseSettings;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager {
    private final KaliMedals plugin;
    private FileConfiguration config;

    public ConfigManager(KaliMedals plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();

        config = plugin.getConfig();
    }

    public MedalsEquipGui getMedalsEquipGui() {
        ConfigurationSection guiSection = config.getConfigurationSection("GUI").
                getConfigurationSection("medals-equip");

        return new MedalsEquipGui(
                MiniMessage.miniMessage().deserialize(guiSection.getString("title")).decoration(TextDecoration.ITALIC, false),
                new InfoSign(
                        MiniMessage.miniMessage().deserialize(guiSection.getConfigurationSection("info-sign").getString("display-name")).decoration(TextDecoration.ITALIC, false),
                        guiSection.getConfigurationSection("info-sign").getStringList("lore")
                ),
                guiSection.getStringList("equip-lore"),
                guiSection.getStringList("unequip-lore"),
                guiSection.getInt("equip-cooldown")
        );
    }

    public MedalsListGui getMedalsListGui() {
        ConfigurationSection guiSection = config.getConfigurationSection("GUI").
                getConfigurationSection("medals-list");

        return new MedalsListGui(
                MiniMessage.miniMessage().deserialize(guiSection.getString("title")).decoration(TextDecoration.ITALIC, false),
                new InfoSign(
                        MiniMessage.miniMessage().deserialize(guiSection.getConfigurationSection("info-sign").getString("display-name")).decoration(TextDecoration.ITALIC, false),
                        guiSection.getConfigurationSection("info-sign").getStringList("lore")
                ),
                guiSection.getStringList("has-lore")
        );
    }

    public MedalsPreviewGui getMedalsPreviewGui() {
        ConfigurationSection guiSection = config.getConfigurationSection("GUI").
                getConfigurationSection("medals-preview");

        return new MedalsPreviewGui(
                guiSection.getString("title"),
                new InfoSign(
                        MiniMessage.miniMessage().deserialize(guiSection.getConfigurationSection("info-sign").getString("display-name")).decoration(TextDecoration.ITALIC, false),
                        guiSection.getConfigurationSection("info-sign").getStringList("lore")
                )
        );
    }

    public Map<String, Medal> getMedals() {
        ConfigurationSection medalsSection = config.getConfigurationSection("medals");

        Map<String, Medal> medals = new HashMap<>();

        for (String id : medalsSection.getKeys(false)) {
            ConfigurationSection currentMedal = medalsSection.getConfigurationSection(id);

            Medal medal = new Medal(
                    id,
                    MiniMessage.miniMessage().deserialize(currentMedal.getString("name-meq")).decoration(TextDecoration.ITALIC, false),
                    currentMedal.getStringList("lore-meq"),
                    MiniMessage.miniMessage().deserialize(currentMedal.getString("name-ml")).decoration(TextDecoration.ITALIC, false),
                    currentMedal.getStringList("lore-ml"),
                    MiniMessage.miniMessage().deserialize(currentMedal.getString("name-mp")).decoration(TextDecoration.ITALIC, false),
                    currentMedal.getStringList("lore-mp"),
                    currentMedal.getString("permission"),
                    currentMedal.getInt("order"),
                    currentMedal.getString("texture"),
                    "",
                    currentMedal.getString("symbol"),
                    MiniMessage.miniMessage().deserialize(currentMedal.getString("action-bar")).decoration(TextDecoration.ITALIC, false)
            );

            List<String> lines = currentMedal.getStringList("hover");
            medal.hover = String.join("<newline>", lines);

            medals.put(id, medal);
        }

        return medals;
    }

    public DatabaseSettings getDatabaseSettings() {
        ConfigurationSection medalsSection = config.getConfigurationSection("database");

        return new DatabaseSettings(
                medalsSection.getString("hostname"),
                medalsSection.getInt("port"),
                medalsSection.getString("database-name"),
                medalsSection.getString("user-name"),
                medalsSection.getString("user-password"),
                medalsSection.getBoolean("use-ssl"),
                medalsSection.getInt("connection-pool-size")
        );
    }
}
