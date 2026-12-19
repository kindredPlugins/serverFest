package at.gaderman.serverFest.fests.game.triggers.passive;

import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public interface PlayerRegainHealthTrigger {
    void onPlayerRegainHealth(EntityRegainHealthEvent event, Player player);
}
