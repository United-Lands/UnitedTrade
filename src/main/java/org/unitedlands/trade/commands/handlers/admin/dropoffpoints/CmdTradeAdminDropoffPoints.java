package org.unitedlands.trade.commands.handlers.admin.dropoffpoints;

import org.bukkit.command.CommandSender;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.commands.CmdTradeAdmin;

@UnitedSubCommand(
        parent = CmdTradeAdmin.class,
        name = "dropoffpoints",
        description = "Admin dropoff point commands",
        usage = "/uta dropoffpoints <command>"
)
public class CmdTradeAdminDropoffPoints implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) { }

}
