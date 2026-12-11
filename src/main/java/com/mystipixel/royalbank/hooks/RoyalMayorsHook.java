package com.mystipixel.royalbank.hooks;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;
import java.util.logging.Logger;

// Reads mayor perk multipliers from RoyalMayors by reflection, so there is no build-time dependency.
// Without RoyalMayors, or if its API can't be reached, every multiplier is 1.0. Call on the main thread.
public final class RoyalMayorsHook {

    private static final String API = "com.mystipixel.royalmayors.api.RoyalModifiers";

    private final Logger logger;
    private final AtomicBoolean failureLogged = new AtomicBoolean();
    private Plugin resolvedFor;
    private Method multiplier;
    private Method serverMultiplier;

    public RoyalMayorsHook(Logger logger) {
        this.logger = logger;
    }

    /** Per-player multiplier for an online player; 1.0 when nothing applies. */
    public double multiplier(UUID player, String key) {
        return resolve() ? invoke(multiplier, player, key) : 1.0;
    }

    /** Server-wide multiplier from the sitting mayor's perks; 1.0 when nothing applies. */
    public double serverMultiplier(String key) {
        return resolve() ? invoke(serverMultiplier, key) : 1.0;
    }

    /** Keeps a multiplier inside [min, max]; anything that is not a usable number counts as 1.0. */
    public static double clamp(double value, double min, double max) {
        if (!Double.isFinite(value) || value <= 0.0) {
            value = 1.0;
        }
        return Math.max(min, Math.min(max, value));
    }

    // re-resolves when the RoyalMayors instance changes (reload, plugman)
    private synchronized boolean resolve() {
        try {
            Plugin plugin = Bukkit.getServer() == null ? null : Bukkit.getPluginManager().getPlugin("RoyalMayors");
            if (plugin == null || !plugin.isEnabled()) {
                return false;
            }
            if (plugin != resolvedFor) {
                resolvedFor = plugin;
                multiplier = null;
                serverMultiplier = null;
                Class<?> api = Class.forName(API, true, plugin.getClass().getClassLoader());
                multiplier = api.getMethod("multiplier", UUID.class, String.class);
                serverMultiplier = api.getMethod("serverMultiplier", String.class);
            }
            return multiplier != null && serverMultiplier != null;
        } catch (Throwable throwable) {
            warnOnce(throwable);
            return false;
        }
    }

    private double invoke(Method method, Object... args) {
        try {
            Object result = method.invoke(null, args);
            return result instanceof Number number ? number.doubleValue() : 1.0;
        } catch (Throwable throwable) {
            warnOnce(throwable);
            return 1.0;
        }
    }

    private void warnOnce(Throwable throwable) {
        if (failureLogged.compareAndSet(false, true)) {
            logger.log(Level.WARNING, "Could not read mayor perks from RoyalMayors; using no modifier", throwable);
        }
    }
}
