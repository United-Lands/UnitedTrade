package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import org.bukkit.command.CommandSender;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.commands.CmdTradeAdmin;

@UnitedSubCommand(
        parent = CmdTradeAdmin.class,
        name = "tradepoints",
        description = "Admin trade point commands",
        usage = "/uta tradepoints <command>"
)
public class CmdTradeAdminTradePoints implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) { }

}
