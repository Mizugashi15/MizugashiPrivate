package net.mizugashi.mizugashiPrivate;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MizugashiPrivate extends JavaPlugin {

    static JavaPlugin plugin;
    static String prefix = "[§bPrivateChest§r]";
    static Map<Player, Boolean> check_wait = new HashMap<>();
    static NamespacedKey key;
    static NamespacedKey name_key;
    static NamespacedKey lock_key;
    static NamespacedKey owner_key;


    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        key = new NamespacedKey(plugin, "key");
        name_key = new NamespacedKey(plugin, "names");
        lock_key = new NamespacedKey(plugin, "lock");
        owner_key = new NamespacedKey(plugin, "owner");
        Bukkit.getPluginManager().registerEvents(new Event(), plugin);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("private")) {
            Player player = (Player) sender;
            if (args.length == 0) {
                player.sendMessage("§7§l========" + prefix + "§7§l========");
                player.sendMessage("/private §eset [プレイヤー名]");
                player.sendMessage("§7➡ コンテナキーを手に持った状態で入力すると");
                player.sendMessage("§7➡ [プレイヤー名]の情報がコンテナキーに追加されます");
                player.sendMessage("§7➡ その状態でコンテナに鍵をかけるとそのプレイヤーにも権限を付与できます");
                player.sendMessage("§7➡ §f⇩複数プレイヤーを選択したい場合の例⇩(最大5名)");
                player.sendMessage("§7➡ §f[プレイヤー名1];[プレイヤー名2];[プレイヤー名3]");
                player.sendMessage("/private §edelete");
                player.sendMessage("§7➡ コンテナキーを持った状態で入力すると");
                player.sendMessage("§7➡ setで追加した鍵のプレイヤーの情報を消すことができます");
                player.sendMessage("§7➡ 既に鍵をかけたコンテナの情報は消えません");
                player.sendMessage("/private §echeck");
                player.sendMessage("§7➡ 待機状態になります");
                player.sendMessage("§7➡ クリックしたコンテナに登録されているプレイヤー名を表示します");
                player.sendMessage("§7➡ もう一度入力すると待機状態解除");
                player.sendMessage("§7§l=====================");
                return true;
            }

            if (args.length == 1) {
                if (args[0].equalsIgnoreCase("item")) {
                    ItemStack item = new ItemStack(Material.GOLDEN_HORSE_ARMOR);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName("§eコンテナキー");
                    List<String> list = new ArrayList<>();
                    list.add("§b========================");
                    list.add("§fコンテナに鍵をかけることができる");
                    list.add("§e⇩鍵をかけることができるコンテナ⇩");
                    list.add("§eチェスト・樽・かまど・燻製機・溶鉱炉");
                    list.add("§fその他コマンドの使い方は/private");
                    list.add("§e追加プレイヤー : なし");
                    list.add("§b========================");
                    meta.setLore(list);
                    meta.setCustomModelData(35);
                    meta.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, true);
                    item.setItemMeta(meta);
                    player.getInventory().addItem(item);
                    return true;
                }

                if (args[0].equalsIgnoreCase("check")) {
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

                if (args[0].equalsIgnoreCase("delete")) {
                    if (player.getInventory().getItemInMainHand().getType().isAir()) {
                        player.sendMessage(prefix + " §cコンテナキーを手に持ってください！");
                        return false;
                    }
                    if (!player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(key)) {
                        player.sendMessage(prefix + " §cコンテナキーを手に持ってください！");
                        return false;
                    }
                    if (!player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(name_key)) {
                        player.sendMessage(prefix + " §cプレイヤーデータがありません！");
                        return false;
                    }
                    ItemMeta meta = player.getInventory().getItemInMainHand().getItemMeta();
                    meta.getPersistentDataContainer().remove(name_key);
                    List<String> list = meta.getLore();
                    list.set(5, "§e追加プレイヤー : なし");
                    meta.setLore(list);
                    player.getInventory().getItemInMainHand().setItemMeta(meta);
                    player.sendMessage(prefix + " §aプレイヤーデータを削除しました");
                    return true;
                }

            }

            if (args.length == 2) {

                if (args[0].equalsIgnoreCase("set")) {
                    if (player.getInventory().getItemInMainHand().getType().isAir()) {
                        player.sendMessage(prefix + " §cコンテナキーを手に持ってください！");
                        return false;
                    }
                    if (!player.getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(key)) {
                        player.sendMessage(prefix + " §cコンテナキーを手に持ってください！");
                        return false;
                    }
                    String[] names = args[1].split(";");
                    if (names.length > 5) {
                        player.sendMessage(prefix + " §c登録できるプレイヤーは5人までです！");
                        return false;
                    }
                    ItemMeta meta = player.getInventory().getItemInMainHand().getItemMeta();
                    meta.getPersistentDataContainer().set(name_key, PersistentDataType.STRING, args[1]);
                    List<String> list = meta.getLore();
                    list.set(5, "§e追加プレイヤー : " + args[1].replace(";", " "));
                    meta.setLore(list);
                    player.getInventory().getItemInMainHand().setItemMeta(meta);
                    player.sendMessage(prefix + " §aコンテナキーにプレイヤー情報を入力しました");
                    player.sendMessage(prefix + " §a権限を追加したいコンテナをクリックしてください");
                    return true;
                }
            }
        }
        return false;
    }
}
