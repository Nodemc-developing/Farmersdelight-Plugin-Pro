package com.huidu.farmersdelight.manager;

import com.huidu.farmersdelight.FarmersDelightPlugin;
import com.huidu.farmersdelight.api.buff.CustomBuffRegistry;
import com.huidu.farmersdelight.api.config.ConfigFileUpdater;
import com.huidu.farmersdelight.effect.EffectManager;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.util.List;
import java.util.function.Consumer;

/** Publishes validated settings together and owns the display and particle tasks. */
public final class BuffSystem {
    private final FarmersDelightPlugin plugin;
    private BuffBossbarManager bossbarManager;
    private BuffParticleManager particles;
    private volatile Settings settings = new Settings(true, null, null);

    public record Settings(boolean enabled, ConfigurationSection display, BuffParticleSettings particles) {
        public static Settings read(YamlConfiguration config, boolean enabled, ConfigurationSection legacy) {
            BuffBossbarManager.validateHudConfig(config);
            BuffParticleSettings particles = BuffParticleSettings.read(config);
            ConfigurationSection display = config.getConfigurationSection("display");
            if (display == null) display = config.createSection("display");
            if (legacy != null) {
                ConfigFileUpdater.copyMissingKeys(legacy, display, List.of("styles", "buffs"));
            }
            return new Settings(enabled && config.getBoolean("enabled", true), display, particles);
        }
    }

    public BuffSystem(FarmersDelightPlugin plugin) {
        this.plugin = plugin;
    }

    public Settings settings() {
        return settings;
    }

    public void configure(Settings settings) {
        this.settings = settings;
        CustomBuffRegistry.setSystemEnabled(settings.enabled());
    }

    public BuffBossbarManager bossbarManagerOrNull() {
        return bossbarManager;
    }

    public void start(Consumer<BuffBossbarManager> registerVisualHandlers) {
        bossbarManager = new BuffBossbarManager(plugin);
        reload();
        bossbarManager.start();
        registerVisualHandlers.accept(bossbarManager);
    }

    public void reload() {
        if (bossbarManager == null) return;
        Settings current = settings;
        bossbarManager.applyConfig(current.display(), current.enabled());
        EffectManager.applyBossbarStyles(current.display().getConfigurationSection("styles"));
        stopParticles();
        if (current.enabled() && current.particles().enabled()) {
            particles = new BuffParticleManager(plugin, current.particles());
            particles.start();
        }
    }

    private void stopParticles() {
        if (particles != null) {
            particles.stop();
            particles = null;
        }
    }

    public void stop() {
        stopParticles();
        if (bossbarManager != null) {
            bossbarManager.stop();
            bossbarManager = null;
        }
    }
}
