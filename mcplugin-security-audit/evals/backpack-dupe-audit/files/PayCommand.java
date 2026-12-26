package dev.example.vault;

import org.bukkit.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

/** /pay {player} {amount}. Wallets are in the MySQL database that all servers share. */
public final class PayCommand implements CommandExecutor {

    private final Wallets wallets;

    public PayCommand(Wallets wallets) {
        this.wallets = wallets;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player from) || args.length != 2) {
            return false;
        }
        Player to = Bukkit.getPlayerExact(args[0]);
        if (to == null) {
            from.sendMessage("That player is not online.");
            return true;
        }
        double amount;
        try {
            amount = Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            return false;
        }
        if (amount <= 0) {
            from.sendMessage("The amount must be more than 0.");
            return true;
        }
        wallets.balance(from.getUniqueId()).thenAcceptBoth(wallets.balance(to.getUniqueId()), (mine, theirs) -> {
            if (mine < amount) {
                from.sendMessage("You do not have enough money.");
                return;
            }
            wallets.setBalance(from.getUniqueId(), mine - amount);
            wallets.setBalance(to.getUniqueId(), theirs + amount);
            from.sendMessage("Paid " + amount + " to " + to.getName() + ".");
        });
        return true;
    }
}
