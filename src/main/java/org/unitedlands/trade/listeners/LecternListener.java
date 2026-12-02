package org.unitedlands.trade.listeners;

import java.util.List;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.trade.classes.events.TradePointValidationEvent;
import org.unitedlands.trade.integrations.floodgate.FloodgateAPIIntegration;
import org.unitedlands.trade.utils.TradeOrderBookUtil;
import org.unitedlands.utils.United;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.event.player.PlayerInsertLecternBookEvent;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.text.event.ClickCallback;

public class LecternListener implements Listener {

    @EventHandler
    public void onLecternInteract(PlayerInteractEvent event) {

        if (event.getClickedBlock() == null)
            return;

        if (event.getClickedBlock().getType() != Material.LECTERN)
            return;

        var block = event.getClickedBlock();
        var tradePoint = UnitedTrade.instance().getTradePointManager().getTradePoint(block);
        if (tradePoint == null)
            return;

        event.setCancelled(true);

        var validationEvent = new TradePointValidationEvent(event.getPlayer(), tradePoint);
        validationEvent.callEvent();

        var player = event.getPlayer();

        // if (!UnitedTrade.instance().getOrderTracker().hasPickupRequirements(player, tradePoint))
        //     return;

        var book = tradePoint.getBook();
        if (book == null) {
            return;
        }

        // Show different UIs to Java and Bedrock players if floodgate is present
        if (!UnitedTrade.instance().useFloodgate()) {
            handleJavaDialogue(player, tradePoint, book, validationEvent);
        } else {
            var floodgate = new FloodgateAPIIntegration(UnitedTrade.instance());
            if (!floodgate.isBedrockPlayer(player))
                handleJavaDialogue(player, tradePoint, book, validationEvent);
            else {
                handleFloodgatePanel(floodgate, player, tradePoint, book, validationEvent);
            }
        }

    }

    private void handleJavaDialogue(Player player, TradePoint tradePoint, ItemStack book, TradePointValidationEvent validationEvent) {

        List<DialogBody> dialogBody = TradeOrderBookUtil.getJavaPanelContent(book, validationEvent.getMessages());

        Dialog dialog = Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(United.miniMessage().get().deserialize(United.messenger().get(player, "tradebook.title")))
                        .body(dialogBody)
                        .build())
                .type(DialogType.confirmation(
                        ActionButton.builder(United.miniMessage().get().deserialize(United.messenger().get(player, "tradebook.accept")))
                                .action(
                                        DialogAction.customClick(
                                                (view, audience) -> {
                                                    if (UnitedTrade.instance().getOrderTracker().acceptTradeOrder(player, tradePoint,
                                                            book)) {
                                                        tradePoint.removeBook();
                                                        var leftover = player.getInventory().addItem(book);
                                                        if (leftover.size() > 0) {
                                                            for (var entry : leftover.entrySet()) {
                                                                player.getLocation().getWorld().dropItemNaturally(
                                                                        player.getLocation(), entry.getValue());
                                                            }
                                                        }
                                                    }
                                                },
                                                ClickCallback.Options.builder().build()))
                                .build(),
                        ActionButton.builder(United.miniMessage().get().deserialize(United.messenger().get(player, "tradebook.cancel"))).build())));

        player.showDialog(dialog);
    }

    private void handleFloodgatePanel(FloodgateAPIIntegration floodgate, Player player, TradePoint tradePoint,
            ItemStack book, TradePointValidationEvent validationEvent) {
        floodgate.sendTradePointOrderPanel(player, tradePoint, book, validationEvent.getMessages());
    }

    @EventHandler
    public void onBookPlace(PlayerInsertLecternBookEvent event) {
        var block = event.getLectern().getBlock();
        var tradePoint = UnitedTrade.instance().getTradePointManager().getTradePoint(block);
        if (tradePoint == null)
            return;

        event.setCancelled(true);
    }

}
