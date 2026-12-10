package com.mystipixel.royalbank.hooks;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class VaultHook {
    private final JavaPlugin plugin;
    private Economy economy;

    public VaultHook(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean setupEconomy() {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> provider = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (provider == null) {
            return false;
        }
        economy = provider.getProvider();
        return economy != null;
    }

    /**
     * Vault's current provider. Looked up on every call, so an economy that registers or is replaced
     * after startup (a higher-priority EcoBits currency, say) is used at once; the last one found is
     * kept if Vault briefly has none.
     */
    public Economy getEconomy() {
        RegisteredServiceProvider<Economy> provider = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (provider != null && provider.getProvider() != null) {
            economy = provider.getProvider();
        }
        return economy;
    }
}
