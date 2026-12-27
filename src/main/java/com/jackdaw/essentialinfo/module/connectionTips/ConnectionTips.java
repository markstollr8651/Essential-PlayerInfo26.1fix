package com.jackdaw.essentialinfo.module.connectionTips;

import com.google.inject.Inject;
import com.jackdaw.essentialinfo.auxiliary.configuration.SettingManager;
import com.jackdaw.essentialinfo.auxiliary.serializer.Deserializer;
import com.jackdaw.essentialinfo.module.AbstractComponent;
import com.jackdaw.essentialinfo.module.VelocityDataDir;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.nio.file.Path;

public class ConnectionTips extends AbstractComponent {
    // class server
    private final String connectionText;
    private final String serverChangeText;
    private final String disconnectionText;
    private final boolean isCustomTextEnabled;

    @Inject
    public ConnectionTips(ProxyServer proxyServer, Logger logger, @VelocityDataDir Path velocityDataDir, SettingManager setting) {
        super(proxyServer, logger, velocityDataDir, setting);
        this.isCustomTextEnabled = setting.isCustomTextEnabled();
        this.connectionText = setting.getConnectionText();
        this.serverChangeText = setting.getServerChangeText();
        this.disconnectionText = setting.getDisconnectionText();
    }

    // listener of player login
    @Subscribe
    public void connect(ServerPostConnectEvent event) {
        connectNote(event);
    }

    // listener of player disconnect
    @Subscribe
    public void disconnect(DisconnectEvent event) {
        disconnectNote(event);
    }

    // note of connect server
    private void connectNote(ServerPostConnectEvent event) {
        Player player = event.getPlayer();
        String playerName = player.getUsername();
        // ServerPostConnectEvent fires after the JoinGame packet has been written to the client,
        // so any message sent here reaches the client after it entered the play state.
        RegisteredServer server = player.getCurrentServer()
                .map(ServerConnection::getServer)
                .orElse(null);
        if (server == null) {
            return;
        }
        String serverName = server.getServerInfo().getName();
        String sendMessage;
        if (event.getPreviousServer() != null) {
            String previousServer = event.getPreviousServer().getServerInfo().getName();
            if (isCustomTextEnabled) {
                if (serverChangeText.isEmpty()) return;
                sendMessage = this.serverChangeText.replace("%player%", playerName).replace("%previousServer%", previousServer).replace("%server%", serverName);
            } else {
                sendMessage = String.join(""
                        , "<gray>"
                        , playerName
                        , ": <u><click:run_command:'/server "
                        , previousServer
                        , "'><hover:show_text:'点击切换服务器。'>["
                        , previousServer
                        , "]</hover></click></u> -> <u><click:run_command:'/server "
                        , serverName
                        , "'><hover:show_text:'点击切换服务器。'>["
                        , serverName
                        , "]</hover></click></u></gray>"
                );
            }
            for (RegisteredServer s : this.proxyServer.getAllServers()) {
                s.sendMessage(Deserializer.miniMessage(sendMessage));
            }
        } else {
            if (isCustomTextEnabled) {
                if (connectionText.isEmpty()) return;
                sendMessage = this.connectionText.replace("%player%", playerName).replace("%server%", serverName);
            } else {
                sendMessage = String.join(""
                        , "<gray>"
                        , playerName
                        , ": 已连接到 <u><hover:show_text:'点击切换服务器。'><click:run_command:'/server "
                        , serverName
                        , "'>["
                        , serverName
                        , "]</click></hover></u>。</gray>"
                );
            }
            for (RegisteredServer s : this.proxyServer.getAllServers()) {
                s.sendMessage(Deserializer.miniMessage(sendMessage));
            }
        }
    }

    //note of disconnect server
    private void disconnectNote(@NotNull DisconnectEvent event) {
        String playerName = event.getPlayer().getUsername();
        String sendMessage;
        if (isCustomTextEnabled) {
            if (disconnectionText.isEmpty()) return;
            sendMessage = this.disconnectionText.replace("%player%", playerName);
        } else {
            sendMessage = String.join(""
                    , "<gray>"
                    , playerName
                    , ": 已退出服务器。</gray>"
            );
        }
        for (RegisteredServer s : this.proxyServer.getAllServers()) {
            s.sendMessage(Deserializer.miniMessage(sendMessage));
        }
    }
}
