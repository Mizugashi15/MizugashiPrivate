package net.mizugashi.mizugashiPrivate;

import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public final class MizugashiPrivate extends JavaPlugin {

    static JavaPlugin plugin;
    static String prefix = "[§bPrivateChest§r]";
    static Map<Player, Boolean> toggle_wait = new HashMap<>();
    static Map<Player, Boolean> set_wait = new HashMap<>();
    static Map<Player, String> set_names = new HashMap<>();
    static Map<Player, Boolean> delete_wait = new HashMap<>();
    static Map<Player, Boolean> check_wait = new HashMap<>();

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        Bukkit.getPluginManager().registerEvents(new Event(), plugin);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("mprivate")) {
            Player player = (Player) sender;
            if (args.length == 0) {
                player.sendMessage("§7§l========" + prefix + "§7§l========");
                player.sendMessage("/mprivate §etoggle");
                player.sendMessage("§7➡ 待機状態になります");
                player.sendMessage("§7➡ クリックしたコンテナのロックを切り替えれます");
                player.sendMessage("§7➡ もう一度入力すると待機状態解除");
                player.sendMessage("/mprivate §eset [プレイヤー名]");
                player.sendMessage("§7➡ 待機状態になります");
                player.sendMessage("§7➡ [プレイヤー名]がクリックしたコンテナにアクセスできるようになります");
                player.sendMessage("§7➡ §f⇩複数プレイヤーを選択したい場合の例⇩(最大5名)");
                player.sendMessage("§7➡ §f[プレイヤー名1];[プレイヤー名2];[プレイヤー名3]");
                player.sendMessage("§7➡ もう一度入力すると待機状態解除");
                TextComponent message = new TextComponent("§7==== §f[2ページ目へ]§r §7====");
                message.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("2ページ目へ")));
                message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/mprivate help 2"));
                player.spigot().sendMessage(message);
                return true;
            }

            if (args.length == 1) {
                if (args[0].equalsIgnoreCase("toggle")) {

                    if (set_wait.containsKey(player) || delete_wait.containsKey(player) || check_wait.containsKey(player)) {
                        if (set_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にset待機状態になっています！");
                            return false;
                        }
                        if (delete_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にdelete待機状態になっています！");
                            return false;
                        }
                        if (check_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にcheck待機状態になっています！");
                            return false;
                        }
                    }

                    if (toggle_wait.containsKey(player)) {
                        toggle_wait.remove(player);
                        player.sendMessage(prefix + " §atoggle待機状態を解除しました");
                        return true;
                    } else {
                        toggle_wait.put(player, true);
                        player.sendMessage(prefix + " §atoggle待機状態になりました");
                        player.sendMessage(prefix + " §aロックを切り替えたいコンテナをクリックしてください");
                        return true;
                    }
                }
                if (args[0].equalsIgnoreCase("delete")) {

                    if (set_wait.containsKey(player) || toggle_wait.containsKey(player) || check_wait.containsKey(player)) {
                        if (set_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にset待機状態になっています！");
                            return false;
                        }
                        if (toggle_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にtoggle待機状態になっています！");
                            return false;
                        }
                        if (check_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にcheck待機状態になっています！");
                            return false;
                        }
                    }
                    if (delete_wait.containsKey(player)) {
                        delete_wait.remove(player);
                        player.sendMessage(prefix + " §adelete待機状態を解除しました");
                        return true;
                    } else {
                        delete_wait.put(player, true);
                        player.sendMessage(prefix + " §adelete待機状態になりました");
                        player.sendMessage(prefix + " §a他プレイヤーの権限を削除したいコンテナをクリックしてください");
                        return true;
                    }
                }
                if (args[0].equalsIgnoreCase("check")) {

                    if (set_wait.containsKey(player) || toggle_wait.containsKey(player) || delete_wait.containsKey(player)) {
                        if (set_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にset待機状態になっています！");
                            return false;
                        }
                        if (toggle_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にtoggle待機状態になっています！");
                            return false;
                        }
                        if (delete_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にdelete待機状態になっています！");
                            return false;
                        }
                    }
                    if (check_wait.containsKey(player)) {
                        check_wait.remove(player);
                        player.sendMessage(prefix + " §acheck待機状態を解除しました");
                        return true;
                    } else {
                        check_wait.put(player, true);
                        player.sendMessage(prefix + " §acheck待機状態になりました");
                        player.sendMessage(prefix + " §a登録されているプレイヤーを知りたいコンテナをクリックしてください");
                        return true;
                    }

                }
            }

            if (args.length == 2) {

                if (args[0].equalsIgnoreCase("set")) {

                    if (toggle_wait.containsKey(player) || delete_wait.containsKey(player) || check_wait.containsKey(player)) {
                        if (toggle_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にtoggle待機状態になっています！");
                            return false;
                        }
                        if (delete_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にdelete待機状態になっています！");
                            return false;
                        }
                        if (check_wait.get(player)) {
                            player.sendMessage(prefix + " §c既にcheck待機状態になっています！");
                            return false;
                        }
                    }

                    if (set_wait.containsKey(player)) {
                        set_wait.remove(player);
                        player.sendMessage(prefix + " §aset待機状態を解除しました");
                        return true;
                    }

                    String[] names = args[1].split(";");
                    if (names.length <= 6) {
                        player.sendMessage(prefix + " §c登録できるプレイヤーは5人までです！");
                        return false;
                    }
                    set_wait.put(player, true);
                    set_names.put(player, args[1]);
                    player.sendMessage(prefix + " §aset待機状態になりました");
                    player.sendMessage(prefix + " §a権限を追加したいコンテナをクリックしてください");
                    return true;

                }

                if (args[0].equalsIgnoreCase("help")) {
                    if (args[1].equalsIgnoreCase("2")) {
                        player.sendMessage("§7§l========" + prefix + "§7§l========");
                        player.sendMessage("/mprivate §edelete");
                        player.sendMessage("§7➡ 待機状態になります");
                        player.sendMessage("§7➡ クリックしたコンテナに登録された追加プレイヤーの権限を剥奪します");
                        player.sendMessage("§7➡ もう一度入力すると待機状態解除");
                        player.sendMessage("/mprivate §echeck");
                        player.sendMessage("§7➡ 待機状態になります");
                        player.sendMessage("§7➡ クリックしたコンテナに登録されているプレイヤー名を表示します");
                        player.sendMessage("§7➡ もう一度入力すると待機状態解除");
                        player.sendMessage("§7§l=====================");
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
