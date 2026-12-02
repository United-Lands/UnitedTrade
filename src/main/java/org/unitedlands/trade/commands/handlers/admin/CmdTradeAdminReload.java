package org.unitedlands.trade.commands.handlers.admin;

import org.bukkit.command.CommandSender;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.registrars.messages.UnitedMessagesRegistrar;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.commands.CmdTradeAdmin;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdmin.class,
        name = "reload",
        description = "Reloads the plugin configuration and data",
        usage = "/uta reload"
)
public class CmdTradeAdminReload implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        var plugin = UnitedTrade.instance();

        United.logger().info("Stopping schedulers...");
        plugin.getOrderTracker().stopTracking();

        United.logger().info("Reloading configs...");

        plugin.reloadConfig();
        plugin.getPriceConfig().reload();

        UnitedMessagesRegistrar.reload(plugin);

        plugin.getOrderTemplateManager().loadTemplates();
        plugin.getShopTemplateManager().loadTemplates();
        plugin.getTradePointManager().loadTradePoints();
        plugin.getDropoffPointManager().loadDropoffPoints();
        plugin.getShopPointManager().loadShopPoints();
        plugin.getOrderTracker().loadTrackedOrders();

        United.logger().info("Starting schedulers...");
        plugin.getOrderTracker().startTracking();

        United.logger().info("Done.");

        United.messenger().send(sender, "reload");
    }

}
