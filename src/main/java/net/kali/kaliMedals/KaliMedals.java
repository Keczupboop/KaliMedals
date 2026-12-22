package net.kali.kaliMedals;

import net.kali.kaliMedals.CMD.MedalsCMD;
import net.kali.kaliMedals.Configs.ConfigManager;
import net.kali.kaliMedals.Configs.MessageManager;
import net.kali.kaliMedals.Database.DatabaseManager;
import net.kali.kaliMedals.GUIs.GuiHolder;
import net.kali.kaliMedals.GUIs.GuiManager;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.Medals.MedalsManager;
import net.kali.kaliMedals.PAPI.PlaceholderAPIExpansion;
import net.kali.kaliMedals.api.APIManager;
import net.kali.kaliMedals.api.KaliMedalsAPI;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class KaliMedals extends JavaPlugin {
    private ConfigManager configManager;
    private MessageManager messageManager;
    private GuiManager guiManager;
    private PermissionManager permissionManager;
    private MedalsManager medalsManager;
    private DatabaseManager databaseManager;
    private Formatter formatter;

    //API
    private APIManager apiManager;

    //MedalID -> Medal
    private Map<String, Medal> medals = new LinkedHashMap<>();

    //UUID -> GuiHolder
    private Map<UUID, GuiHolder> inventories = new HashMap<>();

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        messageManager = new MessageManager(this);
        formatter = new Formatter(this);
        permissionManager = new PermissionManager(this);
        guiManager = new GuiManager(this);
        medalsManager = new MedalsManager(this);

        reload();

        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new PlaceholderAPIExpansion(this).register();
        }
        else {
            Bukkit.getLogger().info("Nie znaleziono PlaceholderAPI na serwerze. Plugin nie będzie korzystał z PAPI.");
        }

        registerCommands();
        Bukkit.getPluginManager().registerEvents(new Listeners(this), this);

        //API
        apiManager = new APIManager(this, medalsManager);
        getServer().getServicesManager().register(
                KaliMedalsAPI.class,
                apiManager,
                this,
                ServicePriority.Normal
        );
    }

    @Override
    public void onDisable() {
        if (databaseManager != null) {
            databaseManager.close();
        }
        getServer().getServicesManager().unregisterAll(this);
    }

    public void reload() {
        //Reloading classes
        configManager.reload();
        messageManager.reload();
        guiManager.reload();

        if (databaseManager != null) {
            databaseManager.close();
        }
        databaseManager = new DatabaseManager(this);
        //Closing GUI
        for (Player p : Bukkit.getOnlinePlayers()) {
            Inventory topInventory = p.getOpenInventory().getTopInventory();

            if (topInventory.getHolder() instanceof GuiHolder) {
                p.closeInventory();
            }
        }
        inventories = new HashMap<>();

        //Sorting medals
        Map<String, Medal> medalsUnsorted = configManager.getMedals();

        medalsUnsorted.entrySet().stream()
                .sorted(Comparator.comparingInt(e -> e.getValue().order))
                .forEach(e -> medals.put(e.getKey(), e.getValue()));

        //This needs medals map to work:
        medalsManager.reload();
    }

    private void registerCommands() {
        MedalsCMD medalsCMD = new MedalsCMD(this);
        PluginCommand cmd = getCommand("medals");
        if (cmd == null) {
            Bukkit.getLogger().severe("Błąd przy włączaniu pluginu KaliMedals. CMD == NULL (registerCommands in KaliMedals file)");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        cmd.setExecutor(medalsCMD);
        cmd.setTabCompleter(medalsCMD);
    }

    public Map<String, Medal> getMedals() {
        return medals;
    }
    public Map<UUID, GuiHolder> getInventories() {
        return inventories;
    }
    public MedalsManager getMedalsManager() {
        return medalsManager;
    }
    public GuiManager getGuiManager() {
        return guiManager;
    }
    public ConfigManager getConfigManager() {
        return configManager;
    }
    public MessageManager getMessageManager() {
        return messageManager;
    }
    public PermissionManager getPermissionManager() {
        return permissionManager;
    }
    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }
    public Formatter getFormatter() {
        return formatter;
    }
}
