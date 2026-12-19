package at.gaderman.serverFest.utils;

import at.gaderman.serverFest.ServerFest;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.flattener.ComponentFlattener;
import net.kyori.adventure.text.flattener.FlattenerListener;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;

public final class TitleAnimations {

    private TitleAnimations() {
    }

    private record StyledChar(String text, Style style) {
    }

    public static ScheduledTask spreadFromCenter(Component text, Collection<Player> players,
                                                 int durationTicks, int holdTicks) {
        return spreadFromCenter(text, Component.empty(), players, durationTicks, holdTicks);
    }

    /// Reveals `text` from the middle outward over `durationTicks`,
    /// then holds the full text for `holdTicks`.
    public static ScheduledTask spreadFromCenter(Component text, Component subtitle, Collection<Player> players,
                                                 int durationTicks, int holdTicks) {
        List<StyledChar> chars = flatten(text);
        int n = chars.size();
        if (n == 0 || durationTicks <= 0) throw new IllegalArgumentException("nothing to animate");

        List<Component> frames = new ArrayList<>(durationTicks);
        for (int tick = 1; tick <= durationTicks; tick++) {
            float t = tick / (float) durationTicks;
            // float eased = 1f - (1f - t) * (1f - t) * (1f - t); // additional ease out
            int count = Math.max(1, Math.round(t * n));
            int start = (n - count) / 2;
            frames.add(build(chars, start, start + count));
        }

        Title.Times times = Title.Times.times(Duration.ZERO, Duration.ofMillis(150), Duration.ZERO);
        Title.Times finalTimes = Title.Times.times(Duration.ZERO, Duration.ofMillis(holdTicks * 50L), Duration.ofMillis(250));

        List<UUID> targets = players.stream().map(Player::getUniqueId).toList();

        final int[] frame = {0};
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(ServerFest.getPlugin(), task -> {
            boolean last = frame[0] == frames.size() - 1;
            Title title = Title.title(frames.get(frame[0]), subtitle, last ? finalTimes : times);

            List<Player> online = new ArrayList<>(targets.size());
            for (UUID id : targets) {
                Player p = Bukkit.getPlayer(id);
                if (p != null) online.add(p);
            }

            online.forEach(player -> {
                player.showTitle(title);
                player.playSound(player, Sound.BLOCK_WOODEN_BUTTON_CLICK_OFF, 2f, 1f);
            });

            if (++frame[0] >= frames.size())
                task.cancel();
        }, 1, 1);
    }

    /// Flattens a component tree into styled code points, resolving inherited styles.
    private static List<StyledChar> flatten(Component component) {
        List<StyledChar> out = new ArrayList<>();
        ComponentFlattener.basic().flatten(component, new FlattenerListener() {
            private final Deque<Style> stack = new ArrayDeque<>();

            @Override
            public void pushStyle(Style style) {
                Style parent = stack.peek();
                stack.push(parent == null ? style : parent.merge(style));
            }

            @Override
            public void component(String text) {
                Style current = stack.isEmpty() ? Style.empty() : stack.peek();
                text.codePoints().forEach(cp ->
                        out.add(new StyledChar(new String(Character.toChars(cp)), current)));
            }

            @Override
            public void popStyle(Style style) {
                stack.pop();
            }
        });
        return out;
    }

    /// Rebuilds a component for chars [from, to), merging runs that share a style.
    private static Component build(List<StyledChar> chars, int from, int to) {
        List<Component> parts = new ArrayList<>();
        StringBuilder run = new StringBuilder();
        Style runStyle = null;

        for (int i = from; i < to; i++) {
            StyledChar c = chars.get(i);
            if (runStyle != null && !runStyle.equals(c.style())) {
                parts.add(Component.text(run.toString(), runStyle));
                run.setLength(0);
            }
            runStyle = c.style();
            run.append(c.text());
        }
        if (runStyle != null) parts.add(Component.text(run.toString(), runStyle));

        Component root = Component.empty();
        return root.children(parts);
    }
}
