package org.unitedlands.trade.commands.handlers.admin.shoppoints;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.unitedlands.annotations.UnitedSubCommand;
import org.unitedlands.registrars.command.UnitedCommandExecutor;
import org.unitedlands.trade.UnitedTrade;
import org.unitedlands.trade.classes.ShopPoint;
import org.unitedlands.utils.United;

@UnitedSubCommand(
        parent = CmdTradeAdminShopPoints.class,
        name = "set",
        description = "Sets a property of the closest shop point",
        usage = "/uta shoppoints set <property> <value>",
        playerOnly = true
)
public class CmdTradeAdminShopPointsSet implements UnitedCommandExecutor {

    private final List<String> propertyList = List.of("template", "refillFrequency", "useGlobalInventory", "minReputation");

    @Override
    public List<String> handleTab(CommandSender sender, String[] args) {
        if (args.length == 1)
            return propertyList;
        if (args.length == 2 && args[0].equals("template"))
            return new ArrayList<>(UnitedTrade.instance().getShopTemplateManager().getShopTemplateKeys());
        return new ArrayList<>();
    }

    @Override
    public void handleCommand(CommandSender sender, String[] args) {

        if (args.length < 2) {
            sendUsage(sender);
            return;
        }

        var plugin = UnitedTrade.instance();

        var player = (Player) sender;
        ShopPoint shopPoint = plugin.getShopPointManager().getClosestShopPointInRadius(player.getLocation(), 2);
        if (shopPoint == null) {
            United.messenger().send(sender, "errors.no-close-shoppoint");
            return;
        }

        setField(shopPoint, args[0], args[1]);
        if (args[0].equals("template"))
            shopPoint.spawnChest();

        plugin.getShopPointManager().saveShopPoint(shopPoint, sender);
    }

    private void setField(ShopPoint shopPoint, String fieldName, String arg) {
        try {
            Field field = ShopPoint.class.getDeclaredField(fieldName);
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
                value = Boolean.parseBoolean(arg);
            } else {
                if (arg.equals("NULL"))
                    value = null;
                else
                    value = arg;
            }

            field.set(shopPoint, value);

        } catch (NoSuchFieldException e) {
            United.logger().error("Field " + fieldName + " does not exist.");
        } catch (IllegalAccessException e) {
            United.logger().error("Unable to access field " + fieldName + ".");
        } catch (NumberFormatException e) {
            United.logger().error("Invalid value for field " + fieldName + ".");
        }
    }

}
