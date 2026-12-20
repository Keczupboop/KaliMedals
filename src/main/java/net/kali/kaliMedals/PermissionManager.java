package net.kali.kaliMedals;

import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.OfflinePlayer;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PermissionManager {
    private final KaliMedals plugin;
    private static LuckPerms luckPerms;

    public PermissionManager(KaliMedals plugin) {
        this.plugin = plugin;
        this.luckPerms = LuckPermsProvider.get();
    }

    public CompletableFuture<Void> givePermission(UUID uuid, String permission) {
        return luckPerms.getUserManager()
                .modifyUser(uuid, user ->
                        user.data().add(
                                Node.builder(permission)
                                        .value(true)
                                        .build()
                        )
                );
    }

    public CompletableFuture<Void> removePermission(
            UUID uuid, String permission) {

        return luckPerms.getUserManager()
                .modifyUser(uuid, user ->
                        user.data().remove(
                                Node.builder(permission)
                                        .value(true)
                                        .build()
                        )
                );
    }

    public static CompletableFuture<User> getUser(UUID uuid) {
        return luckPerms.getUserManager().loadUser(uuid);
    }
}
