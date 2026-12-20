package net.kali.kaliMedals.PAPI;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import net.kali.kaliMedals.Database.PlayerData;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.Formatter;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PlaceholderAPIExpansion extends PlaceholderExpansion {
    private final KaliMedals plugin;

    private final Formatter formatter;

    public PlaceholderAPIExpansion(KaliMedals plugin) {
        this.plugin = plugin;
        this.formatter = plugin.getFormatter();
    }

    @Override
    public @NotNull String getIdentifier() {
        return "kalimedals";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Kali_Jesc";
    }

    @Override
    public @NotNull String getVersion() {
        return "2.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        //kalimedals_medal1
        if (params.startsWith("medal1")) {
            PlayerData data = plugin.getMedalsManager().getEquippedMedals().get(player.getUniqueId());
            if (data == null) return "";

            String id = data.id1;
            Medal medal = plugin.getMedals().get(id);

            if (medal == null) return "";

            String symbol = medal.symbol;

            //kalimedals_medal1_symbol
            //kalimedals_medal1_name
            String rest = params.replace("medal1", "");

            if (rest.equalsIgnoreCase("_symbol")) {
                return medal.symbol;
            }
            else if (rest.equalsIgnoreCase("_name")) {
                return MiniMessage.miniMessage().serialize(medal.nameMEQ);
            }

            String hover = medal.hover;
            hover = formatter.formatHover(hover, player, medal.id);

            symbol = "<hover:show_text:'" + hover + "'>"+ symbol + "</hover>";

            return symbol;
        }
        //kalimedals_medal2
        else if (params.startsWith("medal2")) {
            PlayerData data = plugin.getMedalsManager().getEquippedMedals().get(player.getUniqueId());
            if (data == null) return "";

            String id = data.id2;
            Medal medal = plugin.getMedals().get(id);

            if (medal == null) return "";

            String symbol = medal.symbol;

            //kalimedals_medal2_symbol
            //kalimedals_medal2_name
            String rest = params.replace("medal1", "");

            if (rest.equalsIgnoreCase("_symbol")) {
                return medal.symbol;
            }
            else if (rest.equalsIgnoreCase("_name")) {
                return MiniMessage.miniMessage().serialize(medal.nameMEQ);
            }

            String hover = medal.hover;
            hover = formatter.formatHover(hover, player, medal.id);

            symbol = "<hover:show_text:'" + hover + "'>"+ symbol + "</hover>";

            return symbol;
        }
        //kalimedals_count_{medal}
        else if (params.startsWith("count_")) {
            String medalID = params.replace("count_", "");

            Medal medal = plugin.getMedals().get(medalID);
            if (medal == null) {
                return "";
            }

            return plugin.getMedalsManager().getMedalsCount().get(medalID) == null ? "0" :
                    String.valueOf(plugin.getMedalsManager().getMedalsCount().get(medalID));
        }

        return null;
    }
}
