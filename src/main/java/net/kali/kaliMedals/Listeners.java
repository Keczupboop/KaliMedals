package net.kali.kaliMedals;

import net.kali.kaliMedals.GUIs.GuiHolder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

public class Listeners implements Listener {
    private final KaliMedals plugin;

    public Listeners(KaliMedals plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInvClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        UUID uuid = player.getUniqueId();
        Map<UUID, GuiHolder> inventories = plugin.getInventories();

        if (inventories.containsKey(uuid)) {
            if (event.getView().getTopInventory().getHolder() instanceof GuiHolder) {
                //Dodać PPM i LPM
                event.setCancelled(true);

                if (event.getClick().isLeftClick()) {
                    Consumer<Player> action = inventories.get(uuid).LPMactions.get(event.getRawSlot());

                    if (action != null) {
                        action.accept(player);
                    }
                }
                else if (event.getClick().isRightClick()) {
                    Consumer<Player> action = inventories.get(uuid).PPMactions.get(event.getRawSlot());

                    if (action != null) {
                        action.accept(player);
                    }
                }
            }
            else {
                inventories.remove(uuid);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getDatabaseManager().loadPlayer(event.getPlayer().getUniqueId());
        plugin.getDatabaseManager().loadDate(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getMedalsManager().getEquippedMedals().remove(event.getPlayer().getUniqueId());
    }
}
