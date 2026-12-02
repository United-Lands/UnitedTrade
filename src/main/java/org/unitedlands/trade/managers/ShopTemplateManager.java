package org.unitedlands.trade.managers;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopItem;
import org.unitedlands.trade.classes.ShopTemplate;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.utils.United;

public class ShopTemplateManager {

    private Map<String, ShopTemplate> shopTemplates = new HashMap<>();

    public void loadTemplates() {

        shopTemplates = new HashMap<>();

        String directoryPath = File.separator + "shop_templates";
        File directory = new File(UnitedTrade.instance().getDataFolder(), directoryPath);
        if (!directory.exists()) {
            if (!directory.mkdir()) {
                United.logger().warning("Error creating shop_templates directory.");
            }
        }

        File[] filesList = directory.listFiles();

        if (filesList != null) {
            for (File file : filesList) {
                YamlConfiguration template = null;
                try {
                    template = YamlConfiguration.loadConfiguration(file);
                } catch (Exception ex) {
                    United.logger().error("Couldn't load file: " + file.getName());
                    continue;
                }

                var root = template.getRoot();

                for (var configTemplateKey : root.getKeys(false)) {
                    try {
                        shopTemplates.put(configTemplateKey,
                                parseTemplate(root.getConfigurationSection(configTemplateKey)));
                    } catch (Exception ex) {
                        United.logger().error("Skipping shop template " + configTemplateKey + " in " + file.getName()
                                + ": " + JsonUtils.describe(ex));
                    }
                }
            }

        }

        United.logger().info("Loaded " + shopTemplates.size() + " shop templates from files.");
    }

    private ShopTemplate parseTemplate(ConfigurationSection configTemplate) {

        if (configTemplate == null)
            throw new IllegalArgumentException("not a configuration section");

        ShopTemplate shopTemplate = new ShopTemplate();

        shopTemplate.setBuyCooldown(configTemplate.getLong("buy-cooldown") * 1000);
        shopTemplate.setBuyCooldownPerItem(configTemplate.getBoolean("buy-cooldown-per-item"));
        shopTemplate.setMinReputation(configTemplate.getDouble("up-min-reputation"));

        var templateItemSection = configTemplate.getConfigurationSection("shop-items");
        if (templateItemSection == null)
            throw new IllegalArgumentException("missing shop-items section");

        for (var templateItemKey : templateItemSection.getKeys(false)) {
            var shopItemSection = templateItemSection.getConfigurationSection(templateItemKey);
            if (shopItemSection == null)
                throw new IllegalArgumentException("shop-items." + templateItemKey + " is not a configuration section");

            var shopItem = new ShopItem();
            shopItem.setMaterial(templateItemKey);
            shopItem.setUnitSize(shopItemSection.getInt("unit-size"));
            shopItem.setPrice(shopItemSection.getDouble("price"));

            shopTemplate.getShopItems().add(shopItem);
        }

        return shopTemplate;
    }

    public ShopTemplate getShopTemplate(String key) {
        return shopTemplates.get(key);
    }

    public Set<String> getShopTemplateKeys() {
        return shopTemplates.keySet();
    }

}
