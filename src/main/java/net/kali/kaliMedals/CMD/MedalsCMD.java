package net.kali.kaliMedals.CMD;

import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.PermissionManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MedalsCMD implements CommandExecutor, TabCompleter {
    private final KaliMedals plugin;

    public MedalsCMD(KaliMedals plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player player)) {
            if (nonPlayerCommand(sender, args)) {
                return true;
            }

            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Debilu to dla graczy."));
            return true;
        }

        if (!player.hasPermission("kalimedals.use")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz permisji do tej komendy."));
            return true;
        }

        if (args.length < 1) {
            plugin.getGuiManager().openMedalsGUI(player);
            return true;
        }

        String arg1 = args[0];

        //TEST CMD
        if (arg1.equalsIgnoreCase("test")) {
            Map<String, Integer> medalsCount = plugin.getMedalsManager().getMedalsCount();

            for (Map.Entry<String, Integer> entry : medalsCount.entrySet()) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<yellow>" + entry.getKey() + "<green>: " + entry.getValue()));
            }
            return true;
        }

        if (arg1.equalsIgnoreCase("help")) {
            help(player);
            return true;
        }

        if (arg1.equalsIgnoreCase("lista")) {
            plugin.getGuiManager().openAllMedalsGUI(player);
            return true;
        }

        if (args.length < 2) {
            wrongUsage(player);
            return true;
        }

        String arg2 = args[1];

        if (arg1.equalsIgnoreCase("admin")) {
            return adm(sender, args);
        }

        if (arg1.equalsIgnoreCase("zobacz")) {
            OfflinePlayer target = Bukkit.getOfflinePlayer(arg2);

            if (!target.hasPlayedBefore()) {
                player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Gracz " + arg2 + " nigdy nie wszedł na serwer."));
                return true;
            }

            plugin.getGuiManager().openMedalPreview(player, target);
            return true;
        }

        wrongUsage(player);
        return true;
    }

    private void help(Player player) {
        player.sendMessage(MiniMessage.miniMessage().deserialize(
                "<blue><b>Komendy:</b></blue>"));

        player.sendMessage(MiniMessage.miniMessage().deserialize(
                "\u2003/medale <gray>- Otwiera GUI kolekcji twoich medali"));
        player.sendMessage(MiniMessage.miniMessage().deserialize(
                "\u2003/medale lista <gray>- Wyświetla listę wszystkich medali"));
        player.sendMessage(MiniMessage.miniMessage().deserialize(
                "\u2003/medale zobacz {gracz} <gray>- Wyświetla listę medali zdobytych przez gracza {gracz}"));

        if (player.hasPermission("kalimedals.adm")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "<red><b>Admin:</b></red>"));

            player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/medale admin reload <gray>- Przeładowuje plugin"));
            player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/medale admin add {gracz} {medal} <gray>- Daje permisję do medalu {medal} graczowi {gracz}"));
            player.sendMessage(MiniMessage.miniMessage().deserialize(
                    "\u2003/medale admin remove {gracz} {medal} <gray>- Usuwa permisję do medalu {medal} graczowi {gracz}"));
        }
    }

    private void wrongUsage(CommandSender sender) {
        sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Źle użyta komenda. Zobacz listę komend: /medale help"));
    }

    private boolean nonPlayerCommand(CommandSender sender, String[] args) {
        if (args.length < 1) {
            wrongUsage(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("admin")) {
            return adm(sender, args);
        }

        return false;
    }

    private boolean adm(CommandSender sender, String[] args) {
        if (args.length < 2) {
            wrongUsage(sender);
            return true;
        }

        String arg2 = args[1];

        if (!sender.hasPermission("kalimedals.adm")) {
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz permisji do tej komendy."));
            return true;
        }

        if (arg2.equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Przeładowano plugin."));
            return true;
        }

        if (arg2.equalsIgnoreCase("add")) {
            if (args.length < 4) {
                wrongUsage(sender);
                return true;
            }

            String arg3 = args[2];
            String arg4 = args[3];

            OfflinePlayer target = Bukkit.getOfflinePlayer(arg3);
            UUID targetUUID = target.getUniqueId();

            Medal medal = plugin.getMedals().get(arg4);
            if (medal != null) {
                PermissionManager.getUser(targetUUID).thenAccept(user -> {
                    if (!user.getCachedData().getPermissionData().checkPermission(medal.permission).asBoolean()) {
                        sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Dodano medal <yellow>" + arg4 + " <green>graczowi <yellow>" + arg3 + "<green>!"));

                        if (target.isOnline()) {
                            visual(target.getPlayer(), medal);
                        }
                    }
                    else {
                        sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ten gracz posiada już ten medal (permisję)"));
                    }
                });
                plugin.getMedalsManager().addMedal(target, medal);
                return true;
            }

            sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Medal <yellow>" + arg4 + " <red>nie istnieje!"));
            return true;
        }
        else if (arg2.equalsIgnoreCase("remove")) {
            if (args.length < 4) {
                wrongUsage(sender);
                return true;
            }

            String arg3 = args[2];
            String arg4 = args[3];

            OfflinePlayer target = Bukkit.getOfflinePlayer(arg3);
            UUID targetUUID = target.getUniqueId();

            Medal medal = plugin.getMedals().get(arg4);
            if (medal != null) {
                PermissionManager.getUser(targetUUID).thenAccept(user -> {
                    if (user.getCachedData().getPermissionData().checkPermission(medal.permission).asBoolean()) {
                        sender.sendMessage(MiniMessage.miniMessage().deserialize("<green>Usunięto medal <yellow>" + medal.id + " <green>graczowi " + target.getName()));
                    }
                    else {
                        sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Ten gracz nie posiada tego medalu (permisji)"));
                    }
                });

                plugin.getMedalsManager().removeMedal(target, medal);
                return true;
            }

            sender.sendMessage(MiniMessage.miniMessage().deserialize("<red>Medal <yellow>" + arg4 + " <red>nie istnieje!"));
            return true;
        }

        wrongUsage(sender);
        return true;
    }

    public static void visual(Player player, Medal medal) {

        //Broadcast
        Bukkit.getServer().broadcast(Component.empty()); //First empty line

        Component broadcast = MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <white>" + player.getName() + " zdobył/a medal ")
                .append(medal.nameMEQ);

        Bukkit.getServer().broadcast(broadcast);

        //Title + actionbar
        Component subtitle = MiniMessage.miniMessage()
                        .deserialize("<white>Zdobyłeś/aś medal ")
                        .append(medal.nameMEQ) //Append bc medal.nameMEQ is component
                        .append(MiniMessage.miniMessage().deserialize("<white>!"));

        player.showTitle(Title.title(
                Component.empty(),
                subtitle,
                Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(3500), Duration.ofMillis(1000)) //10 ticks, 70 ticks, 20 ticks
        ));

        player.sendActionBar(medal.actionBar);

        //Sound
        player.playSound(
                player.getLocation(),
                Sound.ENTITY_FOX_EAT,
                100f,
                1f
        );
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        List<String> completes = new ArrayList<>();

        if (!sender.hasPermission("kalimedals.use")) {
            return completes;
        }

        if (args.length == 1) {
            if (sender.hasPermission("kalimedals.adm")) {
                completes.add("admin");
            }
            completes.add("zobacz");
            completes.add("lista");
            completes.add("help");
        }
        else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("admin")) {
                if (sender.hasPermission("kalimedals.adm")) {
                    completes.add("reload");
                    completes.add("add");
                    completes.add("remove");
                }
            }
            else if (args[0].equalsIgnoreCase("zobacz")) {
                for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                    completes.add(onlinePlayer.getName());
                }
            }
        }
        else if (args.length == 3) {
            if (args[0].equalsIgnoreCase("admin") &&
                    (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
                if (sender.hasPermission("kalimedals.adm")) {
                    for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
                        completes.add(onlinePlayer.getName());
                    }
                }
            }
        }
        else if (args.length == 4) {
            if (args[0].equalsIgnoreCase("admin") &&
                    (args[1].equalsIgnoreCase("add") || args[1].equalsIgnoreCase("remove"))) {
                if (sender.hasPermission("kalimedals.adm")) {
                    completes.addAll(plugin.getMedals().keySet());
                }
            }
        }

        return completes;
    }
}
