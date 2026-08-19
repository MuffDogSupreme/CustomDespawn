package xyz.muffdev.customdespawntimer.listeners;

import xyz.muffdev.customdespawntimer.CustomDespawnPlugin;
import xyz.muffdev.customdespawntimer.config.CustomDespawnConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private static final long WELCOME_MESSAGE_DELAY_TICKS = 60L;

    private final CustomDespawnPlugin plugin;
    private final CustomDespawnConfig config;

    public PlayerJoinListener(CustomDespawnPlugin plugin, CustomDespawnConfig config) {
        this.plugin = plugin;
        this.config = config;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!config.isNotifyOpsOnJoin()) {
            return;
        }

        Player player = event.getPlayer();
        if (!player.isOp()) {
            return;
        }

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) {
                return;
            }
            String defaultDespawnTimeString = config.getDefaultDespawnTimeString();
            Component message = Component.text("The item despawn time is overridden by the plugin and is set to ", NamedTextColor.GREEN)
                    .append(Component.text(defaultDespawnTimeString, NamedTextColor.YELLOW));
            player.sendMessage(message);
        }, WELCOME_MESSAGE_DELAY_TICKS);
    }
}
