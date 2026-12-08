package pluginsfix.iceoutput.listener;

import org.bukkit.Bukkit;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.world.WorldLoadEvent;
import pluginsfix.iceoutput.IceOutput;
import pluginsfix.iceoutput.domain.OutputPolicy;

public final class OutputSuppressListener implements Listener {
    private final IceOutput plugin;

    public OutputSuppressListener(IceOutput plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        if (plugin.getPolicy().shouldSuppressAdvancement()) {
            event.message(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onJoin(PlayerJoinEvent event) {
        if (plugin.getPolicy().shouldSuppressJoin()) {
            event.joinMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onQuit(PlayerQuitEvent event) {
        if (plugin.getPolicy().shouldSuppressQuit()) {
            event.quitMessage(null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDeath(PlayerDeathEvent event) {
        if (plugin.getPolicy().shouldSuppressDeath()) {
            event.deathMessage(null);
        }
    }

    @EventHandler
    public void onWorldLoad(WorldLoadEvent event) {
        applyGameRules(event.getWorld(), plugin.getPolicy());
    }

    public static void applyAllWorlds(OutputPolicy policy) {
        for (World world : Bukkit.getWorlds()) {
            applyGameRules(world, policy);
        }
    }

    private static void applyGameRules(World world, OutputPolicy policy) {
        if (!policy.applyGameRules()) {
            return;
        }
        if (policy.shouldSuppressAdvancement()) {
            world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false);
        }
        if (policy.shouldSuppressDeath()) {
            world.setGameRule(GameRule.SHOW_DEATH_MESSAGES, false);
        }
    }
}
