package org.unitedlands.trade.commands;

import org.bukkit.command.CommandSender;
import org.unitedlands.annotations.UnitedCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;

@UnitedCommand(
        name = "unitedtradeadmin",
        aliases = { "uta" },
        description = "Trade Admin commands",
        usage = "/uta <command>",
        permission = "united.trade.admin"
)
public class CmdTradeAdmin implements UnitedCommandExecutor {

    @Override
    public void handleCommand(CommandSender sender, String[] args) { }

}
