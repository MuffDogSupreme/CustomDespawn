package xyz.muffdev.customdespawntimer.commands;

import xyz.muffdev.customdespawntimer.CustomDespawnPlugin;
import xyz.muffdev.customdespawntimer.config.CustomDespawnConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class CustomDespawnCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("reload", "info");

    private final CustomDespawnPlugin plugin;

    public CustomDespawnCommand(CustomDespawnPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length < 1) {
            sendUsage(sender);
            return true;
        }

        if (!sender.hasPermission("customdespawn.reload") && !sender.isOp()) {
            sender.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            plugin.getPluginConfig().loadConfig();
            sender.sendMessage(Component.text("CustomDespawn configuration has been successfully reloaded!", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("info")) {
            sendInfo(sender);
            return true;
        }

        sendUsage(sender);
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("Usage: /customdespawn <reload|info>", NamedTextColor.RED));
    }

    private void sendInfo(CommandSender sender) {
        CustomDespawnConfig config = plugin.getPluginConfig();
        sender.sendMessage(Component.text("=== CustomDespawn ===", NamedTextColor.GOLD));
        sender.sendMessage(Component.text("Default despawn time: ", NamedTextColor.GRAY)
                .append(Component.text(config.getDefaultDespawnTimeString(), NamedTextColor.YELLOW)));
        sender.sendMessage(Component.text("Honor death drops: ", NamedTextColor.GRAY)
                .append(Component.text(String.valueOf(config.isHonorPlayerDeathDrops()), NamedTextColor.YELLOW)));
        sender.sendMessage(Component.text("Ignore custom-named items: ", NamedTextColor.GRAY)
                .append(Component.text(String.valueOf(config.isIgnoreCustomNamedItems()), NamedTextColor.YELLOW)));
        sender.sendMessage(Component.text("Custom rules loaded: ", NamedTextColor.GRAY)
                .append(Component.text(String.valueOf(config.getCustomRules().size()), NamedTextColor.YELLOW)));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1 && (sender.hasPermission("customdespawn.reload") || sender.isOp())) {
            String partial = args[0].toLowerCase();
            return SUBCOMMANDS.stream()
                    .filter(sub -> sub.startsWith(partial))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}
