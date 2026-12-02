package org.unitedlands.trade.managers;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.unitedlands.UnitedLib;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.Order;
import org.unitedlands.trade.classes.OrderBarterItem;
import org.unitedlands.trade.classes.OrderItem;
import org.unitedlands.trade.classes.OrderTemplate;
import org.unitedlands.trade.classes.OrderTemplateItemGroup;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.utils.JsonUtils;
import org.unitedlands.utils.United;

public class OrderTemplateManager {

    private Map<String, OrderTemplate> orderTemplates = new HashMap<>();

    public void loadTemplates() {

        orderTemplates = new HashMap<>();

        String directoryPath = File.separator + "order_templates";
        File directory = new File(UnitedTrade.instance().getDataFolder(), directoryPath);
        if (!directory.exists()) {
            if (!directory.mkdir()) {
                United.logger().warning("Error creating order_templates directory.");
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
                        orderTemplates.put(configTemplateKey,
                                parseTemplate(configTemplateKey, root.getConfigurationSection(configTemplateKey)));
                    } catch (Exception ex) {
                        United.logger().error("Skipping order template " + configTemplateKey + " in " + file.getName()
                                + ": " + JsonUtils.describe(ex));
                    }
                }
            }
        }

        United.logger().info("Loaded " + orderTemplates.size() + " order templates from files.");
    }

    private OrderTemplate parseTemplate(String configTemplateKey, ConfigurationSection configTemplate) {

        if (configTemplate == null)
            throw new IllegalArgumentException("not a configuration section");

        OrderTemplate orderTemplate = new OrderTemplate();

        orderTemplate.setTimelimit(configTemplate.getLong("timelimit") * 1000);
        orderTemplate.setBarter(configTemplate.getBoolean("barter", false));
        orderTemplate.setCommandOnComplete(configTemplate.getString("command-on-complete"));
        orderTemplate.setCommandReplacesPayout(configTemplate.getBoolean("command-replaces-payout", false));
        orderTemplate.setRandomDescriptions(configTemplate.getStringList("random-descriptions"));

        var templateItemSection = configTemplate.getConfigurationSection("order-items");
        if (templateItemSection == null)
            throw new IllegalArgumentException("missing order-items section");

        for (var templateItemKey : templateItemSection.getKeys(false)) {
            var templateItem = templateItemSection.getConfigurationSection(templateItemKey);
            if (templateItem == null)
                throw new IllegalArgumentException("order-items." + templateItemKey + " is not a configuration section");

            OrderTemplateItemGroup item = new OrderTemplateItemGroup();
            item.setMaterials(templateItem.getStringList("materials"));
            if (item.getMaterials().isEmpty())
                throw new IllegalArgumentException("order-items." + templateItemKey + " has no materials");
            item.setUnitSize(templateItem.getInt("unitsize", 0));

            var units = templateItem.getString("units");
            if (units == null)
                throw new IllegalArgumentException("order-items." + templateItemKey + " has no units");

            var split = units.split("-");
            if (split.length == 1) {
                item.setMinUnits(Integer.parseInt(split[0].trim()));
                item.setMaxUnits(Integer.parseInt(split[0].trim()));
            } else if (split.length == 2) {
                item.setMinUnits(Integer.parseInt(split[0].trim()));
                item.setMaxUnits(Integer.parseInt(split[1].trim()));
            } else {
                throw new IllegalArgumentException("order-items." + templateItemKey + " has invalid units " + units);
            }

            orderTemplate.getItemGroups().add(item);
        }

        var barterItemsSection = configTemplate.getConfigurationSection("barter-items");
        if (barterItemsSection != null) {
            for (var barterItemKey : barterItemsSection.getKeys(false)) {
                var barterItem = barterItemsSection.getConfigurationSection(barterItemKey);
                if (barterItem == null)
                    throw new IllegalArgumentException("barter-items." + barterItemKey + " is not a configuration section");
                OrderBarterItem item = new OrderBarterItem();
                item.setMaterial(barterItem.getString("material"));
                item.setAmount(barterItem.getInt("amount", 0));

                orderTemplate.getBarterItems().add(item);
            }
        }

        return orderTemplate;
    }

    public Set<String> getOrderTemplateKeys() {
        return orderTemplates.keySet();
    }

    public Order generateRandomOrder(String templateName, TradePoint tradePoint) {

        var template = orderTemplates.get(templateName);
        if (template == null) {
            United.logger().warning("Unknown template name: " + templateName);
            return null;
        }

        var order = new Order();

        order.setBarter(template.isBarter());
        order.setCommandOnComplete(template.getCommandOnComplete());
        order.setCommandReplacesPayout(template.isCommandReplacesPayout());

        var priceConfig = UnitedTrade.instance().getPriceConfig().get();
        var globalAdjustment = priceConfig.getDouble("global-adjustment", 1d);

        for (var item : template.getItemGroups()) {

            var rnd = new Random();
            var materialName = item.getMaterials().get(rnd.nextInt(0, item.getMaterials().size()));
            var itemStack = UnitedLib.getInstance().getItemFactory().getItemStack(materialName, 1);

            var minAmount = item.getMinUnits() * item.getUnitSize();
            var maxAmount = item.getMaxUnits() * item.getUnitSize();
            var price = priceConfig.getDouble("materials." + materialName, 0d) * globalAdjustment;

            var orderItem = new OrderItem(itemStack, minAmount, maxAmount, price);

            if (itemStack != null) {
                order.getRequiredItems().add(orderItem);
            }
        }

        for (var item : template.getBarterItems()) {

            var itemStack = UnitedLib.getInstance().getItemFactory().getItemStack(item.getMaterial(), item.getAmount());
            if (itemStack != null) {
                order.getBarterItems().add(itemStack);
            }
        }

        order.setCustomer(tradePoint.getCleanOwnerName());
        order.setDescription(template.getRandomDescription());
        order.setTimelimit(template.getTimelimit());
        if (tradePoint != null) {
            order.setTradepointId(tradePoint.getId());
            order.setOrderNo(tradePoint.getAndRaiseOrderNo());
            if (tradePoint.applyContractPenalties()) {
                order.setPenalty(order.getMinPayout() * tradePoint.getContractPenalty());
            }
        }

        return order;
    }

}
