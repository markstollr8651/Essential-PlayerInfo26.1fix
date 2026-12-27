package com.jackdaw.essentialinfo.module.connectMessage;

import com.jackdaw.essentialinfo.auxiliary.serializer.Deserializer;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;

/**
 * The command /epi re-shows the connection message to the executing player.
 */
public final class EpiCommand implements SimpleCommand {

    private final ConnectionMessage connectionMessage;

    public EpiCommand(ConnectionMessage connectionMessage) {
        this.connectionMessage = connectionMessage;
    }

    @Override
    public void execute(Invocation invocation) {
        CommandSource source = invocation.source();
        if (!(source instanceof Player player)) {
            source.sendMessage(Deserializer.miniMessage("<red>该命令仅限玩家使用。</red>"));
            return;
        }
        if (player.getCurrentServer().isEmpty()) {
            source.sendMessage(Deserializer.miniMessage("<red>你尚未连接到任何服务器。</red>"));
            return;
        }
        if (!connectionMessage.showConnectionMessage(player)) {
            source.sendMessage(Deserializer.miniMessage("<red>进服提示尚未配置，无法显示。</red>"));
        }
    }
}
