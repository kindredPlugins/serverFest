package at.gaderman.serverFest.libs.vault;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

public class VaultWallet implements Wallet {
    private final Economy economy;

    private VaultWallet(Economy economy) {
        this.economy = economy;
    }

    public static Wallet tryCreate(Plugin plugin) {
        RegisteredServiceProvider<Economy> rsp =
                plugin.getServer().getServicesManager().getRegistration(Economy.class);
        return rsp == null ? null : new VaultWallet(rsp.getProvider());
    }

    @Override
    public boolean has(Player p, double a) {
        return economy.has(p, a);
    }

    @Override
    public double getBalance(Player p) {
        return economy.getBalance(p);
    }

    @Override
    public boolean depositPlayer(Player player, double amount) {
        return economy.depositPlayer(player, amount).transactionSuccess();
    }

    @Override
    public boolean withdrawPlayer(Player player, double amount) {
        return economy.withdrawPlayer(player, amount).transactionSuccess();
    }

    @Override
    public String format(double a) {
        return economy.format(a);
    }

    @Override
    public String currencyNamePlural() {
        return economy.currencyNamePlural();
    }
}
