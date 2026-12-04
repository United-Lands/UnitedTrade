package org.unitedlands.trade.commands.handlers.admin.shoppoints;

import java.util.UUID;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.utils.United;
import org.unitedlands.trade.classes.ShopPoint;

@UnitedSubCommand(
        parent = CmdTradeAdminShopPoints.class,
        name = "create",
        description = "Creates a shop point at your location",
        usage = "/uta shoppoints create",
        playerOnly = true
)
public class CmdTradeAdminShopPointsCreate implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        var player = (Player) sender;

        ShopPoint shopPoint = new ShopPoint();
        shopPoint.setId(UUID.randomUUID());
        shopPoint.setLocation(player.getLocation());
        shopPoint.setFacing(player.getFacing().getOppositeFace().toString());

        if (!plugin.getShopPointManager().register(shopPoint)) {
            United.messenger().send(sender, "errors.point-already-exists");
            return;
        }
        plugin.getShopPointManager().save(shopPoint, sender);

        shopPoint.spawnChest();
    }

}
