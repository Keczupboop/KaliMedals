package net.kali.kaliMedals;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Formatter {
    private final KaliMedals plugin;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public Formatter(KaliMedals plugin) {
        this.plugin = plugin;
    }

    public List<Component> formatLore(List<String> toFormat, UUID uuid, String medalID) {
        List<Component> lore = new ArrayList<>();

        ZonedDateTime acqZonedDate = plugin.getMedalsManager().getMedalDate(uuid, medalID);
        String acqDate = "Unknown";
        if (acqZonedDate != null) {
            acqDate = acqZonedDate.format(formatter);
        }

        Integer medalCount = plugin.getMedalsManager().getMedalsCount().getOrDefault(medalID, 0);

        for (String line : toFormat) {
            if (line.contains("{acquire_date}")) {
                line = line.replace("{acquire_date}", acqDate);
            }
            if (line.contains("{global_count}")) {
                line = line.replace("{global_count}", medalCount.toString());
            }

            lore.add(MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, false));
        }

        return lore;
    }

    public List<Component> formatPreviewLore(List<String> toFormat, OfflinePlayer player, String medalID) {
        List<Component> toReturn = new ArrayList<>();

        String acqDate = "Unknown";
        if (medalID != null) {
            ZonedDateTime acqZonedDate = plugin.getMedalsManager().getMedalDate(player.getUniqueId(), medalID);
            if (acqZonedDate != null) {
                acqDate = acqZonedDate.format(formatter);
            }
        }

        for (String line : toFormat) {
            if (line.contains("{target_name}")) {
                line = line.replace("{target_name}", player.getName() == null ? "unknown" : player.getName());
            }
            if (line.contains("{acquire_date}")) {
                line = line.replace("{acquire_date}", acqDate);
            }

            toReturn.add(MiniMessage.miniMessage().deserialize(line).decoration(TextDecoration.ITALIC, false));
        }

        return toReturn;
    }

    public Component formatTitle(String title, OfflinePlayer player) {
        String toReturn = title;

        if (toReturn.contains("{target_name}")) {
            toReturn = toReturn.replace("{target_name}", player.getName() == null ? "unknown" : player.getName());
        }

        return MiniMessage.miniMessage().deserialize(toReturn);
    }

    public String formatHover(String hover, Player player, String medalID) {
        String toReturn = hover;

        ZonedDateTime acqZonedDate = plugin.getMedalsManager().getMedalDate(player.getUniqueId(), medalID);
        String acqDate = "Unknown";
        if (acqZonedDate != null) {
            acqDate = acqZonedDate.format(formatter);
        }

        if (toReturn.contains("{acquire_date}")) {
            toReturn = toReturn.replace("{acquire_date}", acqDate);
        }

        return toReturn;
    }
}
