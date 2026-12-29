package com.anyboot.anynocmds.hooks;

import com.anyboot.anynocmds.AnyNoCMDS;
import fr.xephi.authme.api.v3.AuthMeApi;
import fr.xephi.authme.events.LoginEvent;
import fr.xephi.authme.events.LogoutEvent;
import fr.xephi.authme.events.RegisterEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public class AuthMeHook implements Listener {

    private final AnyNoCMDS plugin;
    private final AuthMeApi authMeApi;

    public AuthMeHook(AnyNoCMDS plugin) {
        this.plugin = plugin;
        this.authMeApi = AuthMeApi.getInstance();
    }

    public boolean isAuthenticated(Player player) {
        return authMeApi.isAuthenticated(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogin(LoginEvent event) {
        Player player = event.getPlayer();
        if (player != null && plugin.getConfigCache().authMeEnabled) {
            plugin.getConfigCache().debug("AuthMe login detected for " + player.getName() + ", updating commands.");
            player.updateCommands();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRegister(RegisterEvent event) {
        Player player = event.getPlayer();
        if (player != null && plugin.getConfigCache().authMeEnabled) {
            plugin.getConfigCache().debug("AuthMe register detected for " + player.getName() + ", updating commands.");
            player.updateCommands();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onLogout(LogoutEvent event) {
        Player player = event.getPlayer();
        if (player != null && plugin.getConfigCache().authMeEnabled) {
            plugin.getConfigCache().debug("AuthMe logout detected for " + player.getName() + ", updating commands.");
            player.updateCommands();
        }
    }
}
