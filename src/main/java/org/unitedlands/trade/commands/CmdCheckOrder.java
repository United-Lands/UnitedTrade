package org.unitedlands.trade.commands;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.unitedlands.UnitedLib;
import org.unitedlands.annotations.UnitedCommand;
import org.unitedlands.factories.items.IItemFactory;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.utils.TradeOrderBookUtil;
import org.unitedlands.utils.United;

@UnitedCommand(
        name = "checkorder",
        aliases = { "cto" },
        description = "Command to check the inventory against the currently held order book",
        usage = "/checkorder",
        playerOnly = true
)
public class CmdCheckOrder implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        Player player = (Player) sender;
        IItemFactory itemFactory = UnitedLib.getInstance().getItemFactory();

        var book = player.getInventory().getItemInMainHand();
        if (book == null || !TradeOrderBookUtil.isTradeOrderBook(book)) {
            United.messenger().send(player, "errors.must-hold-trade-book");
            return;
        }

        var requiredItems = TradeOrderBookUtil.getOrder(book).getRequiredItems();
        List<ItemStack> missingItems = TradeOrderBookUtil.getMissingItems(player, requiredItems);

        if (missingItems.isEmpty()) {
            United.messenger().send(player, "checkorder.success");
        } else {
            List<String> missing = new ArrayList<>();
            for (ItemStack item : missingItems) {
                String itemStr = itemFactory.getDisplayName(item);
                itemStr += " x" + item.getAmount();
                missing.add(itemStr);
            }
            United.messenger().send(player, "checkorder.missing", String.join(", ", missing));
        }
    }

}
