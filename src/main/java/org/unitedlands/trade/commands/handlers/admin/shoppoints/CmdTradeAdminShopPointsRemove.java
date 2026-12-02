package org.unitedlands.trade.commands.handlers.admin.shoppoints;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopPoint;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminShopPoints.class,
        name = "remove",
        description = "Removes the closest shop point",
        usage = "/uta shoppoints remove",
        playerOnly = true
)
public class CmdTradeAdminShopPointsRemove implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        var player = (Player) sender;

        ShopPoint shopPoint = plugin.getShopPointManager().getClosestShopPointInRadius(player.getLocation(), 2);
        if (shopPoint == null) {
            United.messenger().send(sender, "errors.no-close-shoppoint");
            return;
        }

        shopPoint.getLocation().getBlock().setType(Material.AIR);

        plugin.getShopPointManager().unregisterShopPoint(shopPoint);
        plugin.getShopPointManager().deleteFile(shopPoint, sender);
    }

}
