package xyz.muffdev.customdespawntimer.config;

import xyz.muffdev.customdespawntimer.CustomDespawnPlugin;
import xyz.muffdev.customdespawntimer.util.TimeParser;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class CustomDespawnConfig {

    private final CustomDespawnPlugin plugin;
    private FileConfiguration config;

    private long defaultDespawnTimeTicks;
    private boolean honorPlayerDeathDrops;
    private long deathDropDespawnTimeTicks;
    private boolean ignoreCustomNamedItems;
    private boolean notifyOpsOnJoin;
    private Set<String> blacklistedWorlds;
    private Map<String, CustomRule> customRules;
    private Map<Material, CustomRule> materialToRule;

    public CustomDespawnConfig(CustomDespawnPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        this.defaultDespawnTimeTicks = TimeParser.parseDurationStringToTicks(config.getString("default-despawn-time", "1m"));
        this.honorPlayerDeathDrops = config.getBoolean("honor-player-death-drops", true);
        this.deathDropDespawnTimeTicks = TimeParser.parseDurationStringToTicks(config.getString("death-drop-despawn-time", "5m"));
        this.ignoreCustomNamedItems = config.getBoolean("ignore-custom-named-items", false);
        this.notifyOpsOnJoin = config.getBoolean("notify-ops-on-join", true);
        this.blacklistedWorlds = config.getStringList("blacklisted-worlds").stream()
                .map(String::toLowerCase)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        this.customRules = loadCustomRules();
        this.materialToRule = buildMaterialLookup(customRules);

        plugin.getLogger().info("Configuration loaded. Default despawn time: "
                + (TimeParser.isUnlimited(defaultDespawnTimeTicks) ? "unlimited" : defaultDespawnTimeTicks + " ticks")
                + ". Loaded " + customRules.size() + " custom rule(s).");
    }

    private Map<String, CustomRule> loadCustomRules() {
        // LinkedHashMap preserves config declaration order so rules are matched top-to-bottom as documented.
        Map<String, CustomRule> rules = new LinkedHashMap<>();
        ConfigurationSection customRulesSection = config.getConfigurationSection("custom-rules");
        if (customRulesSection == null) {
            return Collections.emptyMap();
        }

        for (String key : customRulesSection.getKeys(false)) {
            ConfigurationSection ruleSection = customRulesSection.getConfigurationSection(key);
            if (ruleSection == null) continue;

            String timeString = ruleSection.getString("time");
            List<String> materialNames = ruleSection.getStringList("materials");

            if (timeString == null || materialNames.isEmpty()) {
                plugin.getLogger().warning("Invalid custom rule '" + key + "'. Missing time or materials.");
                continue;
            }

            long timeTicks;
            try {
                timeTicks = TimeParser.parseDurationStringToTicks(timeString);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid time '" + timeString + "' in custom rule '" + key + "'. Skipping rule.");
                continue;
            }

            Set<Material> materials = materialNames.stream()
                    .map(name -> {
                        try {
                            return Material.valueOf(name.toUpperCase());
                        } catch (IllegalArgumentException e) {
                            plugin.getLogger().warning("Invalid material '" + name + "' in custom rule '" + key + "'. Skipping.");
                            return null;
                        }
                    })
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toSet());

            if (!materials.isEmpty()) {
                rules.put(key, new CustomRule(timeTicks, materials));
            }
        }
        return rules;
    }

    private Map<Material, CustomRule> buildMaterialLookup(Map<String, CustomRule> rules) {
        Map<Material, CustomRule> lookup = new EnumMap<>(Material.class);
        for (CustomRule rule : rules.values()) {
            for (Material material : rule.getMaterials()) {
                // First rule (in declared order) covering a material wins.
                lookup.putIfAbsent(material, rule);
            }
        }
        return lookup;
    }

    public long getDefaultDespawnTimeTicks() {
        return defaultDespawnTimeTicks;
    }

    public boolean isHonorPlayerDeathDrops() {
        return honorPlayerDeathDrops;
    }

    public long getDeathDropDespawnTimeTicks() {
        return deathDropDespawnTimeTicks;
    }

    public boolean isIgnoreCustomNamedItems() {
        return ignoreCustomNamedItems;
    }

    public boolean isNotifyOpsOnJoin() {
        return notifyOpsOnJoin;
    }

    public boolean isWorldBlacklisted(String worldName) {
        return blacklistedWorlds.contains(worldName.toLowerCase());
    }

    public Map<String, CustomRule> getCustomRules() {
        return customRules;
    }

    public long resolveDespawnTimeTicks(Material material) {
        CustomRule rule = materialToRule.get(material);
        return rule != null ? rule.getTimeTicks() : defaultDespawnTimeTicks;
    }

    public String getDefaultDespawnTimeString() {
        return config.getString("default-despawn-time", "1m");
    }

    public static class CustomRule {
        private final long timeTicks;
        private final Set<Material> materials;

        public CustomRule(long timeTicks, Set<Material> materials) {
            this.timeTicks = timeTicks;
            this.materials = materials;
        }

        public long getTimeTicks() {
            return timeTicks;
        }

        public Set<Material> getMaterials() {
            return materials;
        }
    }
}