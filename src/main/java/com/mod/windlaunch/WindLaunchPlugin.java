package com.mod.windlaunch;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import com.google.common.io.ByteArrayDataInput;
import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;

public class WindLaunchPlugin extends JavaPlugin implements PluginMessageListener {
    public static final String CHANNEL = "windlaunch:handshake";
    private static final byte MSG_HELLO = 1;
    private static final byte MSG_OK = 2;
    private static final byte MSG_DENY = 3;

    @Override
    public void onEnable() {
        getLogger().info("🌬️ WindLaunchPlugin enabled, registering messaging channel");
        getServer().getMessenger().registerIncomingPluginChannel(this, CHANNEL, this);
        getServer().getMessenger().registerOutgoingPluginChannel(this, CHANNEL);
    }

    @Override
    public void onDisable() {
        getServer().getMessenger().unregisterIncomingPluginChannel(this, CHANNEL);
        getServer().getMessenger().unregisterOutgoingPluginChannel(this, CHANNEL);
        getLogger().info("🔌 WindLaunchPlugin disabled");
    }

    @Override
    @SuppressWarnings("LoggerStringConcat")
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        if (!CHANNEL.equals(channel)) return;
        try {
            ByteArrayDataInput in = ByteStreams.newDataInput(message);
            byte code = in.readByte();
            getLogger().info("↔️ Handshake received from " + player.getName() + " (code=" + code + ")");
            byte response = MSG_DENY;
            if (code == MSG_HELLO) {
                if (player.hasPermission("windlaunch.use")) {
                    response = MSG_OK;
                    getLogger().info("✅ Allowed WindLaunch for " + player.getName());
                } else {
                    response = MSG_DENY;
                    getLogger().info("❌ Denied WindLaunch for " + player.getName() + " (no permission)");
                }
            }
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeByte(response);
            player.sendPluginMessage(this, CHANNEL, out.toByteArray());
            getLogger().info("📤 Replied to " + player.getName() + " with code=" + response);
        } catch (Exception e) {
            getLogger().severe("⚠️ Handshake failed: " + e.getMessage());
        }
    }
}
