package org.unitedlands.trade.commands.handlers.admin.shoppoints;

import org.bukkit.command.CommandSender;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.commands.CmdTradeAdmin;

@UnitedSubCommand(
        parent = CmdTradeAdmin.class,
        name = "shoppoints",
        description = "Admin shop point commands",
        usage = "/uta shoppoints <command>"
)
public class CmdTradeAdminShopPoints implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) { }

}
