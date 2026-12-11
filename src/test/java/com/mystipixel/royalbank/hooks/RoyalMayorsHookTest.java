package com.mystipixel.royalbank.hooks;

import com.mystipixel.royalmayors.api.RoyalModifiers;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

class RoyalMayorsHookTest {

    private final RoyalMayorsHook hook = new RoyalMayorsHook(Logger.getLogger("RoyalMayorsHookTest"));
    private MockedStatic<Bukkit> bukkit;

    @AfterEach
    void tearDown() {
        RoyalModifiers.value = 1.0;
        if (bukkit != null) {
            bukkit.close();
        }
    }

    private Plugin installMayors(boolean enabled) {
        bukkit = mockStatic(Bukkit.class);
        Server server = mock(Server.class);
        PluginManager manager = mock(PluginManager.class);
        Plugin mayors = mock(Plugin.class);
        when(mayors.isEnabled()).thenReturn(enabled);
        when(manager.getPlugin("RoyalMayors")).thenReturn(mayors);
        bukkit.when(Bukkit::getServer).thenReturn(server);
        bukkit.when(Bukkit::getPluginManager).thenReturn(manager);
        return mayors;
    }

    @Test
    void noServerMeansNoModifier() {
        RoyalModifiers.value = 1.7;
        assertEquals(1.0, hook.serverMultiplier("bank_interest"));
        assertEquals(1.0, hook.multiplier(UUID.randomUUID(), "bank_interest"));
    }

    @Test
    void disabledRoyalMayorsMeansNoModifier() {
        installMayors(false);
        RoyalModifiers.value = 1.7;
        assertEquals(1.0, hook.serverMultiplier("bank_interest"));
    }

    @Test
    void readsTheApiWhenRoyalMayorsIsEnabled() {
        installMayors(true);
        RoyalModifiers.value = 1.25;
        assertEquals(1.25, hook.serverMultiplier("bank_interest"));
        assertEquals("bank_interest", RoyalModifiers.lastKey);
        assertEquals(1.25, hook.multiplier(UUID.randomUUID(), "bank_interest"));
    }

    @Test
    void clampKeepsValuesInRange() {
        assertEquals(1.0, RoyalMayorsHook.clamp(1.0, 0.5, 2.0));
        assertEquals(2.0, RoyalMayorsHook.clamp(5.0, 0.5, 2.0));
        assertEquals(0.5, RoyalMayorsHook.clamp(0.1, 0.5, 2.0));
        assertEquals(1.5, RoyalMayorsHook.clamp(1.5, 0.5, 2.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(Double.NaN, 0.5, 2.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(0.0, 0.5, 2.0));
        assertEquals(1.0, RoyalMayorsHook.clamp(Double.POSITIVE_INFINITY, 0.5, 2.0));
    }
}
