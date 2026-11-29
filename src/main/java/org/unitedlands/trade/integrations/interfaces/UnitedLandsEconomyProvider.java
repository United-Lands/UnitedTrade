package org.unitedlands.trade.integrations.interfaces;

import org.bukkit.entity.Player;
import org.unitedlands.unitedlands.classes.BankRecordTransactionType;
import org.unitedlands.unitedlands.managers.UnitedLandsDataManager;
import org.unitedlands.unitedlands.managers.UnitedLandsEconomyManager;
import org.unitedlands.utils.United;

public class UnitedLandsEconomyProvider implements IEconomyProvider {

    
    @Override
    public String format(double amount) {
        return UnitedLandsEconomyManager.instance().format(amount);
    }

    @Override
    public double getPlayerBalance(Player player) {
        return UnitedLandsEconomyManager.instance().getBalance(player.getUniqueId()).doubleValue();
    }

    @Override
    public boolean takeMoneyFromPlayer(Player player, double amount) {
        return UnitedLandsEconomyManager.instance().withdraw(player.getUniqueId(), amount, BankRecordTransactionType.TRADE_NPC, null);
    }

    @Override
    public boolean takeMoneyFromPlayer(Player player, double amount, String reason) {
        return UnitedLandsEconomyManager.instance().withdraw(player.getUniqueId(), amount, BankRecordTransactionType.TRADE_NPC, reason);
    }

    @Override
    public boolean giveMoneyToPlayer(Player player, double amount) {
        return giveMoneyToPlayer(player, amount, null);
    }

    @Override
    public boolean giveMoneyToPlayer(Player player, double amount, String reason) {
        var citizen = UnitedLandsDataManager.instance().getCitizen(player);
        if (citizen == null) {
            United.logger().warning("Could not get citizen data of player " + player.getName());
            return UnitedLandsEconomyManager.instance().deposit(player.getUniqueId(), amount, BankRecordTransactionType.TRADE_NPC, reason);
        }
        return UnitedLandsEconomyManager.instance().depositAndTax(citizen, amount, BankRecordTransactionType.TRADE_NPC, reason);
    }

}
