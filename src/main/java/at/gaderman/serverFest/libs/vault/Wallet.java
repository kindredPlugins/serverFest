package at.gaderman.serverFest.libs.vault;

import org.bukkit.entity.Player;

/// interface abstraction layered around economy access since even imports are not allowed in listeners
public interface Wallet {
    boolean has(Player player, double amount);
    double getBalance(Player player);
    boolean depositPlayer(Player player, double amount);
    boolean withdrawPlayer(Player player, double amount);
    String format(double amount);
    String currencyNamePlural();
}
