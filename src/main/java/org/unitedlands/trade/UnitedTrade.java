package org.unitedlands.trade;

import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.unitedlands.classes.ConfigFile;
import org.unitedlands.trade.integrations.interfaces.DefaultEconomyProvider;
import org.unitedlands.trade.integrations.interfaces.IEconomyProvider;
import org.unitedlands.trade.integrations.interfaces.UnitedLandsEconomyProvider;
import org.unitedlands.trade.integrations.interfaces.VaultEcononyProvider;
import org.unitedlands.trade.integrations.quickshop.QuickShopListener;
import org.unitedlands.trade.listeners.BookListener;
import org.unitedlands.trade.listeners.DropoffPointListener;
import org.unitedlands.trade.listeners.InventoryListener;
import org.unitedlands.trade.listeners.LecternListener;
import org.unitedlands.trade.listeners.SelfListener;
import org.unitedlands.trade.listeners.ServerListener;
import org.unitedlands.trade.managers.DropoffPointManager;
import org.unitedlands.trade.managers.OrderTemplateManager;
import org.unitedlands.trade.managers.OrderTracker;
import org.unitedlands.trade.managers.ShopPointManager;
import org.unitedlands.trade.managers.ShopTemplateManager;
import org.unitedlands.trade.managers.TradePointManager;
import org.unitedlands.trade.utils.DataWriter;
import org.unitedlands.utils.United;

public class UnitedTrade extends JavaPlugin {

    private static UnitedTrade instance;

    public static UnitedTrade instance() {
        return instance;
    }

    private TradePointManager tradePointManager;
    private DropoffPointManager dropoffPointManager;
    private ShopPointManager shopPointManager;
    private ShopTemplateManager shopTemplateManager;
    private OrderTemplateManager orderTemplateManager;
    private OrderTracker orderTracker;

    private IEconomyProvider economyProvider;

    private DataWriter dataWriter;

    private ConfigFile priceConfig;

    private boolean useFloodgate;

    @Override
    public void onEnable() {

        instance = this;

        saveDefaultConfig();

        dataWriter = new DataWriter(this);

        loadConfigs();
        loadManagers();
        loadWrappers();

        registerEvents();

        United.logger().info("UnitedTrade initialized.");
    }

    private void loadConfigs() {
        priceConfig = new ConfigFile(this, "prices.yml");
    }

    private void registerEvents() {
        getServer().getPluginManager().registerEvents(new DropoffPointListener(), this);
        getServer().getPluginManager().registerEvents(new LecternListener(), this);
        getServer().getPluginManager().registerEvents(new ServerListener(this), this);
        getServer().getPluginManager().registerEvents(new SelfListener(), this);
        getServer().getPluginManager().registerEvents(new InventoryListener(), this);
        getServer().getPluginManager().registerEvents(new BookListener(this), this);
    }

    private void loadManagers() {
        tradePointManager = new TradePointManager();
        dropoffPointManager = new DropoffPointManager();
        shopPointManager = new ShopPointManager();
        orderTemplateManager = new OrderTemplateManager();
        shopTemplateManager = new ShopTemplateManager();
        orderTracker = new OrderTracker();
    }

    private void loadWrappers() {
        Plugin towny = Bukkit.getPluginManager().getPlugin("Towny");
        if (towny != null && towny.isEnabled()) {
            United.logger().info("Towny found, enabling wrapper.");
        }
    }

    public void loadIntegrations() {

        // Load priority: UnitedLands, Vault, default

        Plugin ul = Bukkit.getPluginManager().getPlugin("UnitedLands");
        Plugin vault = Bukkit.getPluginManager().getPlugin("Vault");

        if (ul != null && ul.isEnabled()) {
            United.logger().info("Enabling UnitedLands integrations.");
            economyProvider = new UnitedLandsEconomyProvider();
        } else if (vault != null && vault.isEnabled()) {
            try {
                United.logger().info("Enabling Vault integrations.");
                economyProvider = new VaultEcononyProvider();
            } catch (Exception ex) {
                United.logger().warning("Error enabling Vault, falling back to default economy integration.");
                economyProvider = new DefaultEconomyProvider();
            }
        } else {
            economyProvider = new DefaultEconomyProvider();
        }
        Plugin floodgate = Bukkit.getPluginManager().getPlugin("floodgate");
        if (floodgate != null && floodgate.isEnabled()) {
            United.logger().info("Enabling floodgate integrations.");
            useFloodgate = true;
        }
        Plugin quickshop = Bukkit.getPluginManager().getPlugin("QuickShop-Hikari");
        if (quickshop != null && quickshop.isEnabled()) {
            United.logger().info("Enabling QuickShop-Hikarp integrations.");
            getServer().getPluginManager().registerEvents(new QuickShopListener(), this);
        }
    }

    public void loadData() {
        dataWriter.flush();
        runSafely("order templates", orderTemplateManager::loadTemplates);
        runSafely("shop templates", shopTemplateManager::loadTemplates);
        runSafely("trade points", tradePointManager::loadTradePoints);
        runSafely("dropoff points", dropoffPointManager::loadDropoffPoints);
        runSafely("shop points", shopPointManager::loadShopPoints);
        runSafely("tracked orders", orderTracker::loadTrackedOrders);
    }

    public void runSafely(String step, Runnable action) {
        try {
            action.run();
        } catch (Exception ex) {
            getLogger().log(Level.SEVERE, "Failed step: " + step, ex);
        }
    }

    public DataWriter getDataWriter() {
        return dataWriter;
    }

    public TradePointManager getTradePointManager() {
        return tradePointManager;
    }

    public DropoffPointManager getDropoffPointManager() {
        return dropoffPointManager;
    }

    public ShopPointManager getShopPointManager() {
        return shopPointManager;
    }

    public ShopTemplateManager getShopTemplateManager() {
        return shopTemplateManager;
    }

    public OrderTemplateManager getOrderTemplateManager() {
        return orderTemplateManager;
    }

    public OrderTracker getOrderTracker() {
        return orderTracker;
    }

    public ConfigFile getPriceConfig() {
        return priceConfig;
    }

    public IEconomyProvider getEconomyProvider() {
        return economyProvider;
    }

    public boolean useFloodgate() {
        return useFloodgate;
    }

    @Override
    public void onDisable() {
        orderTracker.stopTracking();
        dataWriter.shutdown();
    }

}
