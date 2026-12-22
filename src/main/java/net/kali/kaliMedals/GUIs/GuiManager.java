package net.kali.kaliMedals.GUIs;

import com.destroystokyo.paper.profile.PlayerProfile;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kali.kaliMedals.Configs.Data.*;
import net.kali.kaliMedals.Configs.MessageManager;
import net.kali.kaliMedals.Database.PlayerData;
import net.kali.kaliMedals.KaliMedals;
import net.kali.kaliMedals.Medals.Medal;
import net.kali.kaliMedals.PermissionManager;
import net.kali.kaliMedals.Formatter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerTextures;

import java.net.URL;
import java.util.*;
import java.util.function.Consumer;

public class GuiManager {
    private final KaliMedals plugin;
    private Formatter formatter;

    private Map<String, Medal> medals;

    private GuiHolder medalsEquipTemplate;
    private GuiHolder medalsListTemplate;
    private GuiHolder medalsPreviewTemplate;

    private MedalsEquipGui medalsEquipGui;
    private MedalsListGui medalsListGui;
    private MedalsPreviewGui medalsPreviewGui;
    private PermissionManager permissionManager;
    private MessageManager messageManager;

    private ItemStack nextPage;
    private ItemStack prevPage;

    public GuiManager(KaliMedals plugin) {
        this.plugin = plugin;
        this.formatter = plugin.getFormatter();
        this.permissionManager = plugin.getPermissionManager();
        this.messageManager = plugin.getMessageManager();
    }

    public void reload() {
        medals = plugin.getMedals();

        medalsEquipGui = plugin.getConfigManager().getMedalsEquipGui();
        medalsListGui = plugin.getConfigManager().getMedalsListGui();
        medalsPreviewGui = plugin.getConfigManager().getMedalsPreviewGui();

        medalsEquipTemplate = makeTemplate(medalsEquipGui.infoSign, true);
        medalsListTemplate = makeTemplate(medalsListGui.infoSign, false);
        medalsPreviewTemplate = makeTemplate(medalsPreviewGui.infoSign, false);

        nextPage = makeHead(
                "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZWEyNmU1ZmYxODY3NzhlZWU2ZGJmOThhMTUwNzQzODRjMzIxMWQxNmJlMGYyOTQ2MGJiZDk2NGFlZmYifX19",
                MiniMessage.miniMessage().deserialize("<gray>[→]</gray> <#FFD27F>Następna strona</#FFD27F>").
                        decoration(TextDecoration.ITALIC, false),
                new ArrayList<>());
        prevPage = makeHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTg5ZGQ3YWY0YzgwM2I1Mjg3YzQzMzcwN2M3YzQzN2NjMjhkNTIxYmI2ODJjNDdhNGQzZDVkMmE0OGFmYTYifX19",
                MiniMessage.miniMessage().deserialize("<gray>[←]</gray> <#FFD27F>Poprzednia strona</#FFD27F>").
                        decoration(TextDecoration.ITALIC, false),
                new ArrayList<>());
    }

    //Otwieranie GUI zakładania medali
    public void openMedalsGUI(Player player) {
        UUID uuid = player.getUniqueId();

        PlayerData eqMedals = plugin.getMedalsManager().getEquippedMedals().get(uuid);

        List<GuiHolder> holders = new ArrayList<>();

        //First inventory
        Inventory inv = Bukkit.createInventory(new GuiHolder(), 45, medalsEquipGui.title);
        inv.setContents(medalsEquipTemplate.getInventory().getContents());

        Map<Integer, Consumer<Player>> LPMactions = new HashMap<>(medalsEquipTemplate.LPMactions);
        Map<Integer, Consumer<Player>> PPMactions = new HashMap<>(medalsEquipTemplate.PPMactions);

        int slot = 1;
        int row = 1;
        for (Map.Entry<String, Medal> entry : medals.entrySet()) {
            if (player.hasPermission(entry.getValue().permission)) {
                //Page system
                if (slot >= 8) {
                    slot = 1;
                    row++;
                }
                int actualSlot = slot + row * 9;

                if (actualSlot >= 36) {
                    //Next page
                    slot = 1;
                    row = 1;
                    actualSlot = 10;

                    GuiHolder holder = new GuiHolder();
                    holder.setActions(LPMactions, PPMactions);
                    holder.setInventory(inv);
                    holders.add(holder);

                    inv = Bukkit.createInventory(new GuiHolder(), 45, medalsEquipGui.title);
                    inv.setContents(medalsEquipTemplate.getInventory().getContents());

                    //Reseting maps
                    LPMactions = new HashMap<>(medalsEquipTemplate.LPMactions);
                    PPMactions = new HashMap<>(medalsEquipTemplate.PPMactions);
                }

                //Setting medal in GUI
                Medal medal = entry.getValue();

                ItemStack medalItem = makeHead(medal.texture, medal.nameMEQ, formatter.formatLore(medal.loreMEQ, uuid, medal.id));

                //Checking if player has this medal alrd equipped
                if (eqMedals != null && (eqMedals.id1.equals(medal.id) || eqMedals.id2.equals(medal.id))) {
                    //medal is equipped
                    ItemMeta meta = medalItem.getItemMeta();

                    List<Component> lore = meta.lore();
                    if (lore == null) {
                        lore = new ArrayList<>();
                    }

                    for (String line : medalsEquipGui.unequipLore) {
                        lore.add(MiniMessage.miniMessage().deserialize(PlaceholderAPI.setPlaceholders(player, line)).decoration(TextDecoration.ITALIC, false));
                    }

                    meta.lore(lore);
                    medalItem.setItemMeta(meta);

                    PPMactions.put(actualSlot, p -> {
                        if (plugin.getMedalsManager().unequipMedal(p, medal)) {
                            messageManager.send(p, "unequipped-medal", Map.of(
                                    "medal", MiniMessage.miniMessage().serialize(medal.nameMEQ)
                            ));
                        }
                        openMedalsGUI(p);
                    });
                }
                else {
                    //medal is not equipped
                    ItemMeta meta = medalItem.getItemMeta();

                    List<Component> lore = meta.lore();
                    if (lore == null) {
                        lore = new ArrayList<>();
                    }

                    for (String line : medalsEquipGui.equipLore) {
                        lore.add(MiniMessage.miniMessage().deserialize(PlaceholderAPI.setPlaceholders(player, line)).decoration(TextDecoration.ITALIC, false));
                    }

                    meta.lore(lore);
                    medalItem.setItemMeta(meta);

                    LPMactions.put(actualSlot, p -> {
                        plugin.getMedalsManager().tryEquipMedal(p, medal, medalsEquipGui.equipCooldown);
                        openMedalsGUI(p);
                    });
                }

                inv.setItem(actualSlot, medalItem);

                slot++;
            }
        }
        GuiHolder holderToAdd = new GuiHolder();
        holderToAdd.setActions(LPMactions, PPMactions);
        holderToAdd.setInventory(inv);
        holders.add(holderToAdd);

        //Pages
        int size = holders.size();
        if (size > 1) {
            int currentHolder = 0;
            for (GuiHolder holder : holders) {
                //Next page
                final int nextPageNum = currentHolder + 1;
                if (nextPageNum < size) {
                    holder.getInventory().setItem(43, nextPage);

                    holder.LPMactions.put(43, p -> {
                        plugin.getInventories().put(uuid, holders.get(nextPageNum));
                        player.openInventory(holders.get(nextPageNum).getInventory());
                    });
                }

                if (currentHolder > 0) {
                    holder.getInventory().setItem(42, prevPage);
                    final int prevPageNum = currentHolder - 1;
                    holder.LPMactions.put(42, p -> {
                        plugin.getInventories().put(uuid, holders.get(prevPageNum));
                        player.openInventory(holders.get(prevPageNum).getInventory());
                    });
                }

                currentHolder++;
            }
        }

        plugin.getInventories().put(uuid, holders.getFirst());
        player.openInventory(holders.getFirst().getInventory());
    }

    //Otwieranie GUI listy wszystkich medali
    public void openAllMedalsGUI(Player player) {
        UUID uuid = player.getUniqueId();

        Map<String, Medal> medals = plugin.getMedals();

        List<GuiHolder> holders = new ArrayList<>();

        //First inventory
        Inventory inv = Bukkit.createInventory(new GuiHolder(), 45, medalsListGui.title);
        inv.setContents(medalsListTemplate.getInventory().getContents());

        Map<Integer, Consumer<Player>> LPMactions = new HashMap<>(medalsListTemplate.LPMactions);
        Map<Integer, Consumer<Player>> PPMactions = new HashMap<>(medalsListTemplate.PPMactions);

        int slot = 1;
        int row = 1;
        for (Map.Entry<String, Medal> entry : medals.entrySet()) {
            //Page system
            if (slot >= 8) {
                slot = 1;
                row++;
            }
            int actualSlot = slot + row * 9;

            if (actualSlot >= 36) {
                //Next page
                slot = 1;
                row = 1;
                actualSlot = 10;

                GuiHolder holder = new GuiHolder();
                holder.setActions(LPMactions, PPMactions);
                holder.setInventory(inv);
                holders.add(holder);

                inv = Bukkit.createInventory(new GuiHolder(), 45, medalsListGui.title);
                inv.setContents(medalsListTemplate.getInventory().getContents());

                LPMactions = new HashMap<>(medalsListTemplate.LPMactions);
                PPMactions = new HashMap<>(medalsListTemplate.PPMactions);
            }

            //Setting medal in GUI
            Medal medal = entry.getValue();

            ItemStack medalItem = makeHead(medal.texture, medal.nameML, formatter.formatLore(medal.loreML, uuid, medal.id));

            //Checking if player has this medal and then adding lore that he has it
            if (player.hasPermission(medal.permission)) {
                //Has lore
                ItemMeta meta = medalItem.getItemMeta();

                List<Component> lore = meta.lore();
                if (lore == null) {
                    lore = new ArrayList<>();
                }

                lore.addAll(formatter.formatLore(medalsListGui.hasLore, uuid, medal.id));

                meta.lore(lore);
                medalItem.setItemMeta(meta);
            }

            inv.setItem(actualSlot, medalItem);
            slot++;
        }
        GuiHolder holderToAdd = new GuiHolder();
        holderToAdd.setActions(LPMactions, PPMactions);
        holderToAdd.setInventory(inv);
        holders.add(holderToAdd);

        //Pages
        int size = holders.size();
        if (size > 1) {
            int currentHolder = 0;
            for (GuiHolder holder : holders) {
                //Next page
                final int nextPageNum = currentHolder + 1;
                if (nextPageNum < size) {
                    holder.getInventory().setItem(43, nextPage);

                    holder.LPMactions.put(43, p -> {
                        plugin.getInventories().put(uuid, holders.get(nextPageNum));
                        player.openInventory(holders.get(nextPageNum).getInventory());
                    });
                }

                if (currentHolder > 0) {
                    holder.getInventory().setItem(42, prevPage);
                    final int prevPageNum = currentHolder - 1;
                    holder.LPMactions.put(42, p -> {
                        plugin.getInventories().put(uuid, holders.get(prevPageNum));
                        player.openInventory(holders.get(prevPageNum).getInventory());
                    });
                }

                currentHolder++;
            }
        }

        plugin.getInventories().put(uuid, holders.getFirst());
        player.openInventory(holders.getFirst().getInventory());
    }

    //Otwieranie GUI podglądu medali
    public void openMedalPreview(Player toOpen, OfflinePlayer target) {
        final UUID uuid = target.getUniqueId();
        PermissionManager.getUser(uuid).thenAccept(user -> {
            Bukkit.getScheduler().runTask(plugin, () -> {
                Map<String, Medal> medals = plugin.getMedals();

                List<GuiHolder> holders = new ArrayList<>();

                //First inventory
                Inventory inv = Bukkit.createInventory(new GuiHolder(), 45, formatter.formatTitle(medalsPreviewGui.title, target));
                inv.setContents(medalsPreviewTemplate.getInventory().getContents());

                //InfoSign
                ItemMeta infoMeta = inv.getItem(4).getItemMeta();
                List<Component> infoLore = formatter.formatPreviewLore(medalsPreviewGui.infoSign.lore, target, null);
                infoMeta.lore(infoLore);
                inv.getItem(4).setItemMeta(infoMeta);

                Map<Integer, Consumer<Player>> LPMactions = new HashMap<>(medalsPreviewTemplate.LPMactions);
                Map<Integer, Consumer<Player>> PPMactions = new HashMap<>(medalsPreviewTemplate.PPMactions);

                int slot = 1;
                int row = 1;
                for (Map.Entry<String, Medal> entry : medals.entrySet()) {
                    if (user.getCachedData().getPermissionData().
                            checkPermission(entry.getValue().permission).asBoolean()) {
                        //Page system
                        if (slot >= 8) {
                            slot = 1;
                            row++;
                        }
                        int actualSlot = slot + row * 9;

                        if (actualSlot >= 36) {
                            //Next page
                            slot = 1;
                            row = 1;
                            actualSlot = 10;

                            GuiHolder holder = new GuiHolder();
                            holder.setActions(LPMactions, PPMactions);
                            holder.setInventory(inv);
                            holders.add(holder);

                            inv = Bukkit.createInventory(new GuiHolder(), 45, formatter.formatTitle(medalsPreviewGui.title, target));
                            inv.setContents(medalsPreviewTemplate.getInventory().getContents());

                            //InfoSign
                            infoMeta = inv.getItem(4).getItemMeta();
                            infoMeta.lore(infoLore);
                            inv.getItem(4).setItemMeta(infoMeta);

                            //Reseting maps
                            LPMactions = new HashMap<>(medalsPreviewTemplate.LPMactions);
                            PPMactions = new HashMap<>(medalsPreviewTemplate.PPMactions);
                        }

                        //Setting medal in GUI
                        Medal medal = entry.getValue();

                        ItemStack medalItem = makeHead(medal.texture, medal.nameMP, formatter.formatPreviewLore(medal.loreMP, target, medal.id));
                        inv.setItem(actualSlot, medalItem);

                        slot++;
                    }
                }
                //LOOP END

                GuiHolder holderToAdd = new GuiHolder();
                holderToAdd.setActions(LPMactions, PPMactions);
                holderToAdd.setInventory(inv);
                holders.add(holderToAdd);

                //Pages
                int size = holders.size();
                if (size > 1) {
                    int currentHolder = 0;
                    for (GuiHolder holder : holders) {
                        //Next page
                        final int nextPageNum = currentHolder + 1;
                        if (nextPageNum < size) {
                            holder.getInventory().setItem(43, nextPage);

                            holder.LPMactions.put(43, p -> {
                                plugin.getInventories().put(uuid, holders.get(nextPageNum));
                                toOpen.openInventory(holders.get(nextPageNum).getInventory());
                            });
                        }

                        if (currentHolder > 0) {
                            holder.getInventory().setItem(42, prevPage);
                            final int prevPageNum = currentHolder - 1;
                            holder.LPMactions.put(42, p -> {
                                plugin.getInventories().put(uuid, holders.get(prevPageNum));
                                toOpen.openInventory(holders.get(prevPageNum).getInventory());
                            });
                        }

                        currentHolder++;
                    }
                }

                plugin.getInventories().put(uuid, holders.getFirst());
                toOpen.openInventory(holders.getFirst().getInventory());
            });
        });
    }

    private GuiHolder makeTemplate(InfoSign infoSign, boolean resetMedals) {
        Map<Integer, ItemStack> items = new HashMap<>();
        Map<Integer, Consumer<Player>> LPMactions = new HashMap<>();
        Map<Integer, Consumer<Player>> PPMactions = new HashMap<>();

        //======================//
        //        FILLERS       //
        //======================//
        ItemStack fillerItem = makeItem(Material.GRAY_STAINED_GLASS_PANE, Component.empty(), new ArrayList<>());
        List<Integer> fillerSlots = Arrays.asList(
                 0, 1, 2, 3, 5, 6, 7, 8,
                 9,                  17,
                18,                  26,
                27,                  35,
                36,38,39,40,41,42,43,44 //42,43 prev page / next page
        );

        for (int slot : fillerSlots) {
            items.put(slot, fillerItem);
        }

        //======================//
        //         INFO         //
        //======================//
        List<Component> infoLore = new ArrayList<>();
        infoSign.lore.forEach(l -> infoLore.add(MiniMessage.miniMessage().deserialize(l).decoration(TextDecoration.ITALIC, false)));
        items.put(4, makeItem(Material.BAMBOO_HANGING_SIGN,
                        infoSign.displayName,
                        infoLore
                ));

        //======================//
        //        RESET         //
        //======================//
        if (resetMedals) {
            ItemStack resetBadges = makeHead(
                    "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTljZGI5YWYzOGNmNDFkYWE1M2JjOGNkYTc2NjVjNTA5NjMyZDE0ZTY3OGYwZjE5ZjI2M2Y0NmU1NDFkOGEzMCJ9fX0=",
                    MiniMessage.miniMessage().deserialize("<red>Wyczyść medale").decoration(TextDecoration.ITALIC, false),
                    Arrays.asList(
                            MiniMessage.miniMessage().deserialize("<white>Wyłącza założone medale").decoration(TextDecoration.ITALIC, false),
                            MiniMessage.miniMessage().deserialize("<white>jeżeli posiadasz.").decoration(TextDecoration.ITALIC, false),
                            MiniMessage.miniMessage().deserialize("<white>").decoration(TextDecoration.ITALIC, false),
                            MiniMessage.miniMessage().deserialize("<white>ꐧ <green>LPM <#FFD27F>→ <#F2D5B2>Kliknij aby zresetować").decoration(TextDecoration.ITALIC, false)
                    )
            );

            items.put(37, resetBadges);
            LPMactions.put(37, p -> {
                plugin.getMedalsManager().unequipAll(p);
                openMedalsGUI(p);
            });
        }
        else {
            items.put(37, fillerItem);
        }

        return makeInvHolder(items, LPMactions, PPMactions,45, MiniMessage.miniMessage().deserialize("<red>Nie powinnieneś tego widzieć"));
    }

    public GuiHolder makeInvHolder(Map<Integer, ItemStack> items, Map<Integer, Consumer<Player>> LPMactions, Map<Integer, Consumer<Player>> PPMactions, int size, Component title) {
        Inventory inv = Bukkit.createInventory(new GuiHolder(), size, title);

        for (Map.Entry<Integer, ItemStack> entry : items.entrySet()) {
            inv.setItem(entry.getKey(), entry.getValue());
        }

        GuiHolder holder = new GuiHolder();
        holder.setActions(LPMactions, PPMactions);
        holder.setInventory(inv);

        return holder;
    }

    private ItemStack makeItem(Material material,Component displayName, List<Component> lore) {
        ItemStack item = new ItemStack(material);

        ItemMeta meta = item.getItemMeta();
        meta.lore(lore);
        meta.displayName(displayName);

        item.setItemMeta(meta);

        return item;
    }

    private ItemStack makeHead(String texture, Component displayName, List<Component> lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        try {
            PlayerProfile profile = Bukkit.createProfile(UUID.nameUUIDFromBytes(texture.getBytes()), "");
            PlayerTextures textures = profile.getTextures();

            String decodedTextureJson = new String(Base64.getDecoder().decode(texture));
            String decodedTextureUrl = decodedTextureJson.substring(28, decodedTextureJson.length() - 4);
            textures.setSkin(new URL(decodedTextureUrl));
            profile.setTextures(textures);
            meta.setPlayerProfile(profile);
        } catch (Exception e) {
            e.printStackTrace();
        }

        meta.lore(lore);
        meta.displayName(displayName);

        head.setItemMeta(meta);

        return head;
    }
}
