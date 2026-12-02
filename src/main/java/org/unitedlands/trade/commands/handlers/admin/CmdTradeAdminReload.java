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

        plugin.runSafely("config", plugin::reloadConfig);
        plugin.runSafely("price config", plugin.getPriceConfig()::reload);
        plugin.runSafely("messages", () -> UnitedMessagesRegistrar.reload(plugin));

        plugin.loadData();

        United.logger().info("Starting schedulers...");
        plugin.runSafely("order tracking", plugin.getOrderTracker()::startTracking);

        United.logger().info("Done.");

        United.messenger().send(sender, "reload");
    }

}
