package net.mizugashi.mizugashiPrivate;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import static net.mizugashi.mizugashiPrivate.MizugashiPrivate.*;

public class Event implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onClick(PlayerInteractEvent event) {

        switch (Objects.requireNonNull(event.getClickedBlock()).getType()) {
            case CHEST,BARREL,FURNACE,BLAST_FURNACE,SMOKER -> {
                TileState state = (TileState) event.getClickedBlock().getState();
                if (!event.getPlayer().getName().equalsIgnoreCase(state.getPersistentDataContainer().get(owner_key, PersistentDataType.STRING))) {
                    if (Boolean.TRUE.equals(state.getPersistentDataContainer().get(lock_key, PersistentDataType.BOOLEAN))) {
                        try {
                            if (!event.getPlayer().getName().contains(state.getPersistentDataContainer().get(name_key, PersistentDataType.STRING))) {
                                event.getPlayer().sendMessage(prefix + " §cロックされています！");
                                event.getPlayer().playSound(event.getPlayer(), Sound.BLOCK_CHEST_LOCKED, 1, 1.8F);
                                event.setCancelled(true);
                                return;
                            }
                        } catch (NullPointerException e) {
                            event.getPlayer().sendMessage(prefix + " §cロックされています！");
                            event.getPlayer().playSound(event.getPlayer(), Sound.BLOCK_CHEST_LOCKED, 1, 1.8F);
                            event.setCancelled(true);
                            return;
                        }
                    }
                }
                if (check_wait.containsKey(event.getPlayer())) {
                    event.setCancelled(true);
                    if (event.getPlayer().getName().equalsIgnoreCase(state.getPersistentDataContainer().get(owner_key, PersistentDataType.STRING))) {
                        if (state.getPersistentDataContainer().has(name_key)) {
                            TextComponent component = new TextComponent(state.getPersistentDataContainer().get(name_key, PersistentDataType.STRING).replace(";", " "));
                            event.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, component);
                        } else {
                            TextComponent component = new TextComponent("§a登録されているプレイヤーがいません");
                            event.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, component);
                        }
                    } else {
                        event.getPlayer().sendMessage(prefix + " §cあなたのコンテナではありません！");
                        return;
                    }
                }
                if (event.getPlayer().getInventory().getItemInMainHand().getType().isAir()) {
                    return;
                }
                if (!event.getPlayer().getInventory().getItemInMainHand().hasItemMeta() || !event.getPlayer().getInventory().getItemInMainHand().getItemMeta().getPersistentDataContainer().has(key)) {
                    return;
                }
                ItemMeta meta = event.getPlayer().getInventory().getItemInMainHand().getItemMeta();
                if (meta.getPersistentDataContainer().has(key)) {
                    event.setCancelled(true);
                    if (event.getPlayer().getName().equalsIgnoreCase(state.getPersistentDataContainer().get(owner_key, PersistentDataType.STRING))) {
                        boolean chestlock;
                        if (meta.getPersistentDataContainer().has(name_key)) {
                            state.getPersistentDataContainer().set(name_key, PersistentDataType.STRING, meta.getPersistentDataContainer().get(name_key, PersistentDataType.STRING));
                        } else {
                            state.getPersistentDataContainer().remove(name_key);
                        }
                        if (Boolean.TRUE.equals(state.getPersistentDataContainer().get(lock_key, PersistentDataType.BOOLEAN))) {
                            chestlock = true;
                            state.getPersistentDataContainer().set(lock_key, PersistentDataType.BOOLEAN, false);
                            state.update(true);
                            TextComponent component = new TextComponent("ロックを解除しました");
                            event.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, component);
                            event.getPlayer().playSound(event.getPlayer(), Sound.BLOCK_IRON_DOOR_OPEN, 1, 0.8F);
                        } else {
                            chestlock = false;
                            state.getPersistentDataContainer().set(lock_key, PersistentDataType.BOOLEAN, true);
                            state.update(true);
                            TextComponent component = new TextComponent("ロックしました");
                            event.getPlayer().spigot().sendMessage(ChatMessageType.ACTION_BAR, component);
                            event.getPlayer().playSound(event.getPlayer(), Sound.BLOCK_IRON_DOOR_CLOSE, 1, 1.8F);
                        }
                        if (event.getClickedBlock().getType() == Material.CHEST) {
                            if (!isSingle(event.getClickedBlock())) {
                                Chest pairChest = getPairChest(event.getClickedBlock());
                                TileState pair_state = (TileState) pairChest.getBlock().getState();
                                if (meta.getPersistentDataContainer().has(name_key)) {
                                    pair_state.getPersistentDataContainer().set(name_key, PersistentDataType.STRING, meta.getPersistentDataContainer().get(name_key, PersistentDataType.STRING));
                                } else {
                                    pair_state.getPersistentDataContainer().remove(name_key);
                                }
                                if (chestlock) {
                                    pair_state.getPersistentDataContainer().set(lock_key, PersistentDataType.BOOLEAN, false);
                                    pair_state.update(true);
                                } else {
                                    pair_state.getPersistentDataContainer().set(lock_key, PersistentDataType.BOOLEAN, true);
                                    pair_state.update(true);
                                }
                            }
                        }
                    } else {
                        event.getPlayer().sendMessage(prefix + " §cあなたのコンテナではありません！");
                        return;
                    }
                }
            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        switch (event.getBlockPlaced().getType()){
            case CHEST,BARREL,FURNACE,BLAST_FURNACE,SMOKER -> {
                TileState state = (TileState) event.getBlockPlaced().getState();
                state.getPersistentDataContainer().set(owner_key, PersistentDataType.STRING, event.getPlayer().getName());
                state.getPersistentDataContainer().set(lock_key, PersistentDataType.BOOLEAN, false);
                state.update(true);
            }
        }
    }

    @EventHandler
    public void onLogout(PlayerQuitEvent event) {
        check_wait.remove(event.getPlayer());
    }

    public boolean isSingle(Block block) {
        org.bukkit.block.data.type.Chest chest = (org.bukkit.block.data.type.Chest) block.getBlockData();
        return chest.getType() == org.bukkit.block.data.type.Chest.Type.SINGLE;
    }

    public Chest getPairChest(Block block) {

        Map<BlockFace, BlockFace> LEFT_TABLE = new EnumMap<>(BlockFace.class);
        Map<BlockFace, BlockFace> RIGHT_TABLE = new EnumMap<>(BlockFace.class);
        LEFT_TABLE.put(BlockFace.NORTH, BlockFace.EAST);
        LEFT_TABLE.put(BlockFace.SOUTH, BlockFace.WEST);
        LEFT_TABLE.put(BlockFace.WEST, BlockFace.NORTH);
        LEFT_TABLE.put(BlockFace.EAST, BlockFace.SOUTH);
        RIGHT_TABLE.put(BlockFace.NORTH, BlockFace.WEST);
        RIGHT_TABLE.put(BlockFace.SOUTH, BlockFace.EAST);
        RIGHT_TABLE.put(BlockFace.WEST, BlockFace.SOUTH);
        RIGHT_TABLE.put(BlockFace.EAST, BlockFace.NORTH);

        org.bukkit.block.data.type.Chest chest = (org.bukkit.block.data.type.Chest) block.getBlockData();

        Map<BlockFace, BlockFace> table = null;
        if (chest.getType() == org.bukkit.block.data.type.Chest.Type.LEFT) {
            table = LEFT_TABLE;
        } else if (chest.getType() == org.bukkit.block.data.type.Chest.Type.RIGHT) {
            table = RIGHT_TABLE;
        }

        BlockFace face = chest.getFacing();

        BlockFace pairface = table.get(face);

        Block pairChest = block.getRelative(pairface);

        return (Chest) pairChest.getState();
    }

}
