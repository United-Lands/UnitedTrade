package org.unitedlands.trade.integrations.floodgate;

import java.util.List;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.geysermc.cumulus.form.SimpleForm;
import org.geysermc.floodgate.api.FloodgateApi;
import org.geysermc.floodgate.api.player.FloodgatePlayer;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.utils.TradeOrderBookUtil;
import org.unitedlands.utils.United;

import net.kyori.adventure.text.Component;

public class FloodgateAPIIntegration {

    private final UnitedTrade plugin;
    private final FloodgateApi instance;

    public FloodgateAPIIntegration(UnitedTrade plugin) {
        this.plugin = plugin;
        this.instance = FloodgateApi.getInstance();
    }

    public FloodgateApi getInstance() {
        return instance;
    }

    public boolean isBedrockPlayer(Player player) {
        return instance.isFloodgatePlayer(player.getUniqueId());
    }

    public void sendTradePointOrderPanel(Player player, TradePoint tradePoint, ItemStack book, List<Component> validationWarnigs) {
        var content = TradeOrderBookUtil.getFloodgatePanelContent(book, validationWarnigs);
        FloodgatePlayer floodgateplayer = FloodgateApi.getInstance().getPlayer(player.getUniqueId());
        floodgateplayer.sendForm(
                SimpleForm.builder()
                        .title(United.messenger().get(player, "tradebook.title-owner", tradePoint.getCleanOwnerName()))
                        .content(content)
                        .button(United.messenger().get(player, "tradebook.accept"))
                        .validResultHandler(response -> handleClick(player, tradePoint, book)));
    }

    public void sendBookPanel(Player player, ItemStack book) {
        var content = TradeOrderBookUtil.getFloodgatePanelContent(book, null);
        FloodgatePlayer floodgateplayer = FloodgateApi.getInstance().getPlayer(player.getUniqueId());
        floodgateplayer.sendForm(
                SimpleForm.builder()
                        .title(United.messenger().get(player, "tradebook.title"))
                        .content(content));
    }

    private void handleClick(Player player, TradePoint tradePoint, ItemStack book) {
        if (plugin.getOrderTracker().acceptTradeOrder(player, tradePoint, book)) {
            tradePoint.removeBook();
            var leftover = player.getInventory().addItem(book);
            if (leftover.size() > 0) {
                for (var entry : leftover.entrySet()) {
                    player.getLocation().getWorld().dropItemNaturally(player.getLocation(), entry.getValue());
                }
            }
        }

    }
}
