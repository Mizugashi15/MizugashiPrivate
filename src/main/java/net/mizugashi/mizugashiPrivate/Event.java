package net.mizugashi.mizugashiPrivate;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;

import static net.mizugashi.mizugashiPrivate.MizugashiPrivate.*;

public class Event implements Listener {

    @EventHandler
    public void onClick(PlayerInteractEvent event) {

        if (event.getClickedBlock().getType() == Material.CHEST || event.getClickedBlock().getType() == Material.BARREL || event.getClickedBlock().getType() == Material.SHULKER_BOX){
            if (toggle_wait.containsKey(event.getPlayer())) {
                event.setCancelled(true);

            }
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (event.getBlockPlaced().getType() == Material.CHEST || event.getBlockPlaced().getType() == Material.BARREL || event.getBlockPlaced().getType() == Material.SHULKER_BOX) {
            if (event.getBlockPlaced().getState() instanceof TileState tileState) {
                tileState.getPersistentDataContainer().set(new NamespacedKey(plugin, "owner"), PersistentDataType.STRING, event.getPlayer().getName());
                tileState.update(true);
            }
        }
    }

    @EventHandler
    public void onLogout(PlayerQuitEvent event) {
        if (toggle_wait.containsKey(event.getPlayer()) || set_wait.containsKey(event.getPlayer()) || delete_wait.containsKey(event.getPlayer()) || check_wait.containsKey(event.getPlayer())) {
            toggle_wait.remove(event.getPlayer());
            set_wait.remove(event.getPlayer());
            delete_wait.remove(event.getPlayer());
            check_wait.remove(event.getPlayer());
        }
    }

}
