package org.unitedlands.trade.commands.handlers.admin.dropoffpoints;

import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.DropoffPoint;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminDropoffPoints.class,
        name = "remove",
        description = "Removes the closest dropoff point",
        usage = "/uta dropoffpoints remove",
        playerOnly = true
)
public class CmdTradeAdminDropoffPointsRemove implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length != 0) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();
        var player = (Player) sender;

        DropoffPoint dropoffPoint = plugin.getDropoffPointManager().getClosestDropoffPointInRadius(player.getLocation(), 2);
        if (dropoffPoint == null) {
            United.messenger().send(sender, "errors.no-close-dropoffpoint");
            return;
        }

        dropoffPoint.getLocation().getBlock().setType(Material.AIR);

        plugin.getDropoffPointManager().unregisterDropoffPoint(dropoffPoint);
        plugin.getDropoffPointManager().deleteFile(dropoffPoint, sender);
    }

}
