package xyz.muffdev.customdespawntimer;

import xyz.muffdev.customdespawntimer.commands.CustomDespawnCommand;
import xyz.muffdev.customdespawntimer.config.CustomDespawnConfig;
import xyz.muffdev.customdespawntimer.listeners.ItemSpawnListener;
import xyz.muffdev.customdespawntimer.listeners.PlayerJoinListener;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class CustomDespawnPlugin extends JavaPlugin {

    private static CustomDespawnPlugin instance;
    private CustomDespawnConfig pluginConfig;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        pluginConfig = new CustomDespawnConfig(this);

        getServer().getPluginManager().registerEvents(new ItemSpawnListener(this, pluginConfig), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this, pluginConfig), this);

        CustomDespawnCommand executor = new CustomDespawnCommand(this);
        PluginCommand command = getCommand("customdespawn");
        if (command != null) {
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        } else {
            getLogger().severe("Failed to register the 'customdespawn' command. Is plugin.yml corrupted?");
        }

        getLogger().info("CustomDespawn has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("CustomDespawn has been disabled!");
    }

    public static CustomDespawnPlugin getInstance() {
        return instance;
    }

    public CustomDespawnConfig getPluginConfig() {
        return pluginConfig;
    }
}