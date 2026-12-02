package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "removetemplate",
        description = "Removes an order template from the closest trade point",
        usage = "/uta tradepoints removetemplate <template|ALL>",
        playerOnly = true
)
public class CmdTradeAdminTradePointsRemoveTemplate implements UnitedCommandExecutor {

    @Override
    public List<String> handleTab(CommandSender sender, String[] args) {
        if (args.length == 1) {
            return new ArrayList<>(UnitedTrade.instance().getOrderTemplateManager().getOrderTemplateKeys());
        }
        return new ArrayList<>();
    }

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 1) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        Player player = (Player) sender;

        var tradePoint = plugin.getTradePointManager().getClosestTradepointInRadius(player.getLocation(), 2);
        if (tradePoint == null) {
            United.messenger().send(sender, "errors.no-close-tradepoint");
            return;
        }

        if (args[0].equals("ALL")) {
            tradePoint.getOrderTemplates().clear();
            plugin.getTradePointManager().saveTradePoint(tradePoint, sender);
        } else {
            if (tradePoint.getOrderTemplates().remove(args[0]))
                plugin.getTradePointManager().saveTradePoint(tradePoint, sender);
        }
    }

}
