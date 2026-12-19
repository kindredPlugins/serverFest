package at.gaderman.serverFest.fests.game.implementations.tournament.pvp;

import at.gaderman.serverFest.gui.ActionInventory;
import at.gaderman.serverFest.utils.ItemUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.stream.Collectors;

/// Central voting GUI for the {@link PVPKit} of {@link at.gaderman.serverFest.fests.game.implementations.tournament.PVPTournament}
/// Players can open this instance and offer their vote, the winning game can be decided from here
public class PVPKitVoteGUI extends ActionInventory {

    private static final int ROW_START = 9;   // second row: slots 9-17
    private static final int ROW_WIDTH = 9;

    private final Map<UUID, PVPKit> voteMap = new HashMap<>();

    public PVPKitVoteGUI() {
        super(27, Component.text("Vote for a kit", NamedTextColor.GOLD));
        updateItems();
    }

    @Override
    protected void initializeInventory(int size, Component inventoryName) {
        super.initializeInventory(size, inventoryName);

        fillWithFillItem();
    }

    private void updateItems() {
        PVPKit[] kits = PVPKit.values();
        if (kits.length > ROW_WIDTH) {
            throw new IllegalStateException(
                    "PVPKit has " + kits.length + " entries, but the row only fits " + ROW_WIDTH);
        }

        for (int i = 0; i < kits.length; i++) {
            PVPKit kit = kits[i];
            int slot = slotFor(i, kits.length);

            inventory.setItem(slot, createKitItem(kit));

            defineInventoryAction(slot, event -> {
                if (!(event.getWhoClicked() instanceof Player player)) return;

                voteMap.put(player.getUniqueId(), kit);
                player.playSound(player, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1f);
                player.sendActionBar(Component.text("You voted for ", NamedTextColor.WHITE)
                        .append(kit.displayName()));
                player.closeInventory();
                updateItems();
            });
        }
    }

    private static int slotFor(int index, int count) {
        if (count == 1) return ROW_START + ROW_WIDTH / 2;
        return ROW_START + Math.round(index * (ROW_WIDTH - 1f) / (count - 1));
    }

    private ItemStack createKitItem(PVPKit kit) {
        ItemStack item = ItemUtils.createBasicUIItem(kit.icon(), kit.displayName(), kit.description());
        int amount = (int) voteMap.values().stream().filter(votedKit -> votedKit == kit).count();
        item.setAmount(Math.max(amount, 1));
        return item;
    }

    /// Obtains the winning kit by votes, if it is a tie, will take a random one
    public PVPKit obtainWinningKit() {
        if(voteMap.isEmpty())
            return PVPKit.values()[(int) (Math.random() * PVPKit.values().length)];

        EnumMap<PVPKit, Long> countedVotes = voteMap.values().stream()
                .collect(Collectors.groupingBy(k -> k,
                        () -> new EnumMap<>(PVPKit.class), Collectors.counting()));
        long highestVotes = countedVotes.values().stream().reduce(Long::max).orElse(0L);
        List<PVPKit> chosenGames = new ArrayList<>(PVPKit.values().length);
        countedVotes.forEach((kit, votes) -> {
            if(votes >= highestVotes)
                chosenGames.add(kit);
        });

        return chosenGames.get((int) (Math.random() * chosenGames.size()));
    }
}
