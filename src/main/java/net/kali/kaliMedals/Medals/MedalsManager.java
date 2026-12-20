package net.kali.kaliMedals.Medals;

import net.kali.kaliMedals.Database.PlayerData;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.PermissionManager;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public class MedalsManager {
    private final KaliMedals plugin;
    private PermissionManager permissionManager;

    //UUID -> PlayerData
    private Map<UUID, PlayerData> equippedMedals = new HashMap<>();

    //UUID -> (MedalID -> Date)
    private Map<UUID, Map<String, LocalDateTime>> medalsDates = new ConcurrentHashMap<>();

    //MedalID -> MedalCount
    private Map<String, Integer> medalsCount = new ConcurrentHashMap<>();

    //UUID -> Long
    private Map<UUID, Long> equipCooldowns = new HashMap<>();

    public MedalsManager(KaliMedals plugin) {
        this.plugin = plugin;
        this.permissionManager = plugin.getPermissionManager();
    }

    public void reload() {
        medalsCount = new ConcurrentHashMap<>();
        plugin.getDatabaseManager().loadMedalsCount();
    }

    public void addMedal(OfflinePlayer player, Medal medal) {
        AtomicReference<Boolean> hasPermission = new AtomicReference<>(false);
        UUID uuid = player.getUniqueId();
        PermissionManager.getUser(uuid).thenAccept(user -> {
            hasPermission.set(user.getCachedData().getPermissionData().checkPermission(medal.permission).asBoolean());
        });
        if (hasPermission.get())
            return;

        permissionManager.givePermission(uuid, medal.permission);

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        //I think I can assume that here can't be user who is alr in medalsCount
        //Saving date to map
        medalsDates.computeIfAbsent(uuid, key -> new ConcurrentHashMap<>())
                .put(medal.id, now);
        //Adding 1 to count od that medal
        //If medal.id does not exist in map then return medal.id -> 1 else return existing id -> existing int + 1
        medalsCount.merge(medal.id, 1, Integer::sum);

        plugin.getDatabaseManager().saveDate(uuid, medal);
    }

    public void removeMedal(OfflinePlayer player, Medal medal) {
        UUID uuid = player.getUniqueId();

        if (!equippedMedals.containsKey(uuid)) {
            plugin.getDatabaseManager().loadPlayer(uuid);
        }

        unequipMedal(player, medal);
        permissionManager.removePermission(uuid, medal.permission);
        //Removing date from map
        medalsDates.computeIfPresent(uuid, (key, dates) -> {
            dates.remove(medal.id);
            return dates.isEmpty() ? null : dates;
        });
        //If medal.id exists in map then check if count is greater than 1 if so count -= 1 else delete entry from map
        medalsCount.computeIfPresent(medal.id, (key, count) -> {
            if (count > 1) {
                return count - 1;
            }
            return null;
        });

        plugin.getDatabaseManager().removeDateAsync(uuid.toString(), medal.id);
    }

    public void tryEquipMedal(Player player, Medal medal, int cooldown) {
        if (!player.hasPermission(medal.permission)) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie posiadasz dostępu do tego medalu."));
            return;
        }

        UUID uuid = player.getUniqueId();

        if (hasCooldown(uuid)) {
            String remaining = String.format(Locale.US, "%.1f", getRemainingCooldown(uuid));

            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Poczekaj jeszcze " + remaining + " sekund."));

            return;
        }

        String id = medal.id;

        PlayerData eqMedals = equippedMedals.get(uuid);

        if (eqMedals == null) eqMedals = new PlayerData("none", "none");

        if (!eqMedals.id1.equals("none") && !eqMedals.id2.equals("none")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Możesz maksymalnie założyć 2 medale na raz."));
            return;
        }

        if (eqMedals.id1.equals(id) || eqMedals.id2.equals(id)) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Masz już założony ten medal."));
            return;
        }

        if (eqMedals.id1.equals("none")) {
            eqMedals.id1 = id;
        }
        else {
            eqMedals.id2 = id;
        }

        equippedMedals.put(uuid, eqMedals);
        plugin.getDatabaseManager().save(uuid);

        player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <white>Założono medal " + MiniMessage.miniMessage().serialize(medal.nameMEQ) +  "<white>!"));
        setCooldown(uuid, cooldown);
    }

    public void unequipAll(Player player) {
        UUID uuid = player.getUniqueId();
        PlayerData data = equippedMedals.get(uuid);

        if (data != null && data.id1.equals("none") && data.id2.equals("none")) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <red>Nie masz założonych żadnych medali."));
        }
        else {
            equippedMedals.put(player.getUniqueId(), new PlayerData("none", "none"));
            plugin.getDatabaseManager().save(player.getUniqueId());

            player.sendMessage(MiniMessage.miniMessage().deserialize("<white>ꐠ <#A0A0A0>» <white>Zresetowano wszystkie założone medale."));
        }
    }

    public boolean unequipMedal(OfflinePlayer player, Medal medal) {
        UUID uuid = player.getUniqueId();
        String id = medal.id;

        PlayerData eqMedals = equippedMedals.get(uuid);

        if (eqMedals == null) return false;

        if (eqMedals.id1.equals(id)) {
            eqMedals.id1 = "none";
            plugin.getDatabaseManager().save(uuid);
            return true;
        }
        else if (eqMedals.id2.equals(id)) {
            eqMedals.id2 = "none";
            plugin.getDatabaseManager().save(uuid);
            return true;
        }

        return false;
    }

    public ZonedDateTime getMedalDate(UUID uuid, String id) {
        if (medalsDates.get(uuid) == null || medalsDates.get(uuid).get(id) == null) {
            return null;
        }
        LocalDateTime date = medalsDates.get(uuid).get(id);

        if (date != null) {
            return date
                    .atZone(ZoneOffset.UTC)
                    .withZoneSameInstant(
                            ZoneId.of("Europe/Warsaw")
                    );
        }
        return null;
    }

    public boolean hasCooldown(UUID uuid) {
        Long cooldownEnd = equipCooldowns.get(uuid);

        return cooldownEnd != null && System.currentTimeMillis() < cooldownEnd;
    }

    public void setCooldown(UUID uuid, int seconds) {
        long cooldownEnd = System.currentTimeMillis() + (seconds * 1000L);

        equipCooldowns.put(uuid, cooldownEnd);
    }

    public double getRemainingCooldown(UUID uuid) {
        Long cooldownEnd = equipCooldowns.get(uuid);

        if (cooldownEnd == null) {
            return 0.0;
        }

        return Math.max(0.0, (cooldownEnd - System.currentTimeMillis()) / 1000.0);
    }

    public Map<UUID, PlayerData> getEquippedMedals() {
        return equippedMedals;
    }

    public Map<UUID, Map<String, LocalDateTime>> getMedalsDates() {
        return medalsDates;
    }

    public Map<String, Integer> getMedalsCount() {
        return medalsCount;
    }
}
