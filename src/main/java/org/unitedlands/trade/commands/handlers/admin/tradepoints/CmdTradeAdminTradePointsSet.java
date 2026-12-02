package org.unitedlands.trade.commands.handlers.admin.tradepoints;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.TradePoint;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminTradePoints.class,
        name = "set",
        description = "Sets a property of the closest trade point",
        usage = "/uta tradepoints set <property> <value>",
        playerOnly = true
)
public class CmdTradeAdminTradePointsSet implements UnitedCommandExecutor {

    private final List<String> propertyList = List.of("currentOrderNo", "enabled", "name", "ownerName",
            "pickupCooldown", "applyContractPenalties", "contractPenalty", "requiredPermissions",
            "blacklistedPermissions", "replaceBookOnRestock", "customRestockFrequency", "minReputation",
            "reputationOnComplete", "reputationOnFail");
    private final List<String> multiWordPropertyList = List.of("requiredPermissionsError", "blacklistedPermissionsError");

    @Override
    public List<String> handleTab(CommandSender sender, String[] args) {
        if (args.length == 1) {
            var fullList = new ArrayList<String>(propertyList);
            fullList.addAll(multiWordPropertyList);
            return fullList;
        }
        return new ArrayList<>();
    }

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length < 2) {
            sendUsage(sender);
            return;
        }

        if (!propertyList.contains(args[0]) && !multiWordPropertyList.contains(args[0])) {
            United.messenger().send(sender, "errors.unknown-property", args[0]);
            return;
        }

        var plugin = UnitedTrade.instance();

        Player player = (Player) sender;
        var tradePoint = plugin.getTradePointManager().getClosestTradepointInRadius(player.getLocation(), 2);
        if (tradePoint == null) {
            United.messenger().send(sender, "errors.no-close-tradepoint");
            return;
        }

        var value = multiWordPropertyList.contains(args[0])
                ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : args[1];
        if (!setField(sender, tradePoint, args[0], value))
            return;

        plugin.getTradePointManager().saveTradePoint(tradePoint, sender);
    }

    private boolean setField(CommandSender sender, TradePoint tradePoint, String fieldName, String arg) {
        try {
            Field field = TradePoint.class.getDeclaredField(fieldName);
            field.setAccessible(true);

            Class<?> fieldType = field.getType();

            Object value;
            if (fieldType == int.class || fieldType == Integer.class) {
                value = Integer.parseInt(arg);
            } else if (fieldType == double.class || fieldType == Double.class) {
                value = Double.parseDouble(arg);
            } else if (fieldType == long.class || fieldType == Long.class) {
                value = Long.parseLong(arg);
            } else if (fieldType == boolean.class || fieldType == Boolean.class) {
                if (!arg.equalsIgnoreCase("true") && !arg.equalsIgnoreCase("false"))
                    throw new IllegalArgumentException("Not a boolean: " + arg);
                value = Boolean.parseBoolean(arg);
            } else {
                if (arg.equals("NULL"))
                    value = null;
                else
                    value = arg;
            }

            field.set(tradePoint, value);
            return true;

        } catch (NoSuchFieldException | IllegalAccessException e) {
            United.logger().error("Unable to set field " + fieldName + ": " + e.getMessage());
            United.messenger().send(sender, "errors.unknown-property", fieldName);
            return false;
        } catch (IllegalArgumentException e) {
            United.messenger().send(sender, "errors.invalid-property-value", arg, fieldName);
            return false;
        }
    }

}
