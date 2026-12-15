/**
 * Copyright © 2026 marioogg <a href="https://github.com/marioogg">https://github.com/marioogg</a>
 * <p>
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * <p>
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * @author marioogg
 */
package me.marioogg.mlogin.velocity.listener;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import me.marioogg.mlogin.api.auth.AuthService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

// Backends trust whoever reaches them, so until a player logs in the auth server is the only one
// they may join, whether on their first connection or through /server
public class AuthGateListener {

    private final ProxyServer proxy;
    private final AuthService authService;
    private final String authServer;

    public AuthGateListener(ProxyServer proxy, AuthService authService, String authServer) {
        this.proxy = proxy;
        this.authService = authService;
        this.authServer = authServer;
    }

    // Last, so no other plugin can send the player elsewhere after this check
    @Subscribe(order = PostOrder.LAST)
    public void onPreConnect(ServerPreConnectEvent event) {
        Player player = event.getPlayer();
        Optional<RegisteredServer> target = event.getResult().getServer();

        if (target.isEmpty() || authService.isAuthenticated(player.getUniqueId())) return;
        if (target.get().getServerInfo().getName().equalsIgnoreCase(authServer)) return;

        Optional<RegisteredServer> auth = proxy.getServer(authServer);

        if (player.getCurrentServer().isEmpty() && auth.isPresent()) {
            event.setResult(ServerPreConnectEvent.ServerResult.allowed(auth.get()));
            return;
        }

        event.setResult(ServerPreConnectEvent.ServerResult.denied());
        player.sendMessage(Component.text("You have to log in first.", NamedTextColor.RED));
    }
}
