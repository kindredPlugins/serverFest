package at.gaderman.serverFest.fests.game.definition;

import at.gaderman.serverFest.ServerFest;
import at.gaderman.serverFest.fests.game.implementations.race.MountRace;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;

import java.util.ArrayList;
import java.util.List;

public class MountRaceDefinition implements GameDefinition {

    @Override
    public Material iconType() {
        return Material.SADDLE;
    }

    @Override
    public Component iconName() {
        return Component.text("Mount Race", NamedTextColor.GOLD);
    }

    @Override
    public List<Component> iconLore() {
        Component nautilus = ServerFest.supportsChatObjects
                ? MiniMessage.miniMessage().deserialize("<sprite:\"minecraft:items\":item/nautilus_spawn_egg>")
                : Component.empty();

        ArrayList<Component> description = new ArrayList<>(4);
        description.add(
                Component.text("Ride along a track on a mount passing through ")
                        .append(Component.text("hoops", NamedTextColor.YELLOW))
                        .append(Component.text(".")));
        description.add(
                Component.text("Use ")
                        .append(Component.keybind("key.sneak", NamedTextColor.GOLD))
                        .append(Component.text(" to teleport to the last checkpoint."))
        );

        if (MountRace.WATER_SECTIONS) {
            description.add(
                    Component.text("Jumping in ")
                            .append(Component.text("water ", TextColor.color(0x345fda)))
                            .append(Component.text("switches to a "))
                            .append(nautilus)
                            .append(Component.text(" Nautilus", TextColor.color(0xbd594c)))
                            .append(Component.text("."))
            );
        }

        description.add(Component.text("Pass through all hoops in order to win."));

        return description;
    }

}
