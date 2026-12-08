package pluginsfix.iceoutput;

import java.io.File;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import pluginsfix.iceoutput.domain.OutputPolicy;
import pluginsfix.iceoutput.listener.OutputSuppressListener;

public final class IceOutput extends JavaPlugin implements CommandExecutor, TabCompleter {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");
    private OutputPolicy policy;
    private YamlConfiguration messages;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadSettings();
        Bukkit.getPluginManager().registerEvents(new OutputSuppressListener(this), this);
        PluginCommand cmd = getCommand("iceoutput");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }
    }

    public void reloadSettings() {
        reloadConfig();
        File msgFile = new File(getDataFolder(), "messages.yml");
        if (!msgFile.exists()) {
            saveResource("messages.yml", false);
        }
        this.messages = YamlConfiguration.loadConfiguration(msgFile);
        this.policy = new OutputPolicy(
                getConfig().getBoolean("hide-advancements", true),
                getConfig().getBoolean("hide-join", true),
                getConfig().getBoolean("hide-quit", true),
                getConfig().getBoolean("hide-death", true),
                getConfig().getBoolean("apply-gamerules", true)
        );
        OutputSuppressListener.applyAllWorlds(policy);
    }

    public OutputPolicy getPolicy() {
        return policy;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("iceoutput.admin")) {
            sender.sendMessage(color(messages.getString("no-permission", "")));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadSettings();
            sender.sendMessage(color(messages.getString("reloaded", "")));
            return true;
        }
        sender.sendMessage(color(messages.getString("usage", "")));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (sender.hasPermission("iceoutput.admin") && args.length == 1 && "reload".startsWith(args[0].toLowerCase())) {
            return List.of("reload");
        }
        return List.of();
    }

    private static String color(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        Matcher matcher = HEX_PATTERN.matcher(input);
        StringBuilder buffer = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(buffer, ChatColor.of("#" + matcher.group(1)).toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}
