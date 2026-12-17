package at.gaderman.serverFest.gui.input;

import at.gaderman.serverFest.ServerFest;
import io.papermc.paper.event.packet.UncheckedSignChangeEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.block.sign.Side;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Consumer;

public class NumericPlayerInput implements Listener {

    private final Player player;
    private final Consumer<Optional<Double>> onInput;
    private final Location fakeSignLocation;

    public NumericPlayerInput(Player player, Consumer<Optional<Double>> onInput) {
        this.player = player;
        this.onInput = onInput;

        fakeSignLocation = player.getLocation().clone().add(0, 3, 0);

        player.sendBlockChange(fakeSignLocation, Material.OAK_SIGN.createBlockData());
        player.openVirtualSign(fakeSignLocation, Side.FRONT);

        Bukkit.getPluginManager().registerEvents(this, ServerFest.getPlugin());
    }

    private void closeWithInput(@Nullable Double value) {
        onInput.accept(Optional.ofNullable(value));
        HandlerList.unregisterAll(this);
    }

    @EventHandler
    public void onSignConfirm(UncheckedSignChangeEvent event) {
        if (event.getPlayer() != player) return;

        try {
            double value = Double.parseDouble(PlainTextComponentSerializer.plainText().serialize(event.lines().getFirst()));
            closeWithInput(value);
        } catch (Exception ex) {
            player.playSound(player, Sound.ENTITY_ITEM_BREAK, 1f, 1f);
            closeWithInput(null);
        } finally {
            player.sendBlockChange(fakeSignLocation, fakeSignLocation.getWorld().getBlockData(fakeSignLocation));
        }
    }
}
