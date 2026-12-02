package org.unitedlands.trade.commands.handlers.admin.shoppoints;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopPoint;
import org.unitedlands.trade.utils.FieldHelper;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminShopPoints.class,
        name = "info",
        description = "Shows information about the closest shop point",
        usage = "/uta shoppoints info",
        playerOnly = true
)
public class CmdTradeAdminShopPointsInfo implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        Player player = (Player) sender;
        ShopPoint shopPoint = UnitedTrade.instance().getShopPointManager().getClosestShopPointInRadius(player.getLocation(), 2);
        if (shopPoint == null) {
            United.messenger().send(sender, "errors.no-close-shoppoint");
            return;
        }

        United.messenger().sendRaw(player, FieldHelper.getFieldValuesString(ShopPoint.class, shopPoint));
    }

}
