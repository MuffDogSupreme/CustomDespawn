package xyz.muffdev.customdespawntimer.listeners;

import xyz.muffdev.customdespawntimer.CustomDespawnPlugin;
import xyz.muffdev.customdespawntimer.config.CustomDespawnConfig;
import xyz.muffdev.customdespawntimer.util.TimeParser;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

public class ItemSpawnListener implements Listener {

    private final CustomDespawnPlugin plugin;
    private final CustomDespawnConfig config;
    private final NamespacedKey isPlayerDeathDropKey;

    // Set while manually re-dropping a dead player's items so onItemSpawn defers to the death-drop rule
    // instead of racing it with the default/custom rule during the synchronous dropItemNaturally() call.
    private boolean processingDeathDrops = false;

    public ItemSpawnListener(CustomDespawnPlugin plugin, CustomDespawnConfig config) {
        this.plugin = plugin;
        this.config = config;
        this.isPlayerDeathDropKey = new NamespacedKey(plugin, "is_player_death_drop");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (!config.isHonorPlayerDeathDrops()) {
            return;
        }

        List<ItemStack> drops = new ArrayList<>(event.getDrops());
        event.getDrops().clear();

        processingDeathDrops = true;
        try {
            for (ItemStack itemStack : drops) {
                if (itemStack == null || itemStack.getType() == Material.AIR) {
                    continue;
                }

                Item itemEntity = event.getEntity().getWorld().dropItemNaturally(
                        event.getEntity().getLocation(), itemStack
                );
                if (itemEntity != null) {
                    itemEntity.getPersistentDataContainer().set(
                            isPlayerDeathDropKey, PersistentDataType.BOOLEAN, true
                    );
                    applyDespawnTime(itemEntity, config.getDeathDropDespawnTimeTicks());
                }
            }
        } finally {
            processingDeathDrops = false;
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        if (processingDeathDrops) {
            return;
        }

        Item item = event.getEntity();
        String worldName = item.getWorld().getName();

        if (config.isWorldBlacklisted(worldName)) {
            return;
        }

        if (item.getPersistentDataContainer().has(isPlayerDeathDropKey, PersistentDataType.BOOLEAN)) {
            return;
        }

        ItemStack stack = item.getItemStack();
        if (config.isIgnoreCustomNamedItems() && stack.hasItemMeta() && stack.getItemMeta().hasDisplayName()) {
            return;
        }

        applyDespawnTime(item, config.resolveDespawnTimeTicks(stack.getType()));
    }

    /**
     * Paper's public API has no way to directly set a despawn rate, and the vanilla age-shifting
     * trick (pre-seeding ticksLived) breaks for any duration longer than the server's configured
     * despawn age (or when that age has been customized away from the 6000-tick default). Instead,
     * age-based despawn is disabled entirely and removal is scheduled ourselves, which is accurate
     * for any duration and independent of server-specific despawn-rate settings.
     */
    private void applyDespawnTime(Item item, long ticks) {
        item.setUnlimitedLifetime(true);

        if (TimeParser.isUnlimited(ticks)) {
            return;
        }

        long delay = Math.max(1, Math.min(ticks, Integer.MAX_VALUE));
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (item.isValid()) {
                item.remove();
            }
        }, delay);
    }
}
