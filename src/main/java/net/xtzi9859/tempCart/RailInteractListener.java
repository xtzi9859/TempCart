package net.xtzi9859.tempCart;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.vehicle.VehicleExitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.Material;

public class RailInteractListener implements Listener {
    private final TempCart plugin;
    private final NamespacedKey userFlagKey;
    public RailInteractListener(TempCart plugin, NamespacedKey userFlagKey) {
        this.plugin = plugin;
        this.userFlagKey = userFlagKey;
    }

    @EventHandler
    public void onRailInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) return;

        ItemStack item = event.getItem();
        if (event.hasItem() && item != null && item.getType() == Material.MINECART) return;

        Player player = event.getPlayer();
        if (player.getVehicle() instanceof Minecart || player.isSneaking()) return;

        Block clickedBlock = event.getClickedBlock();
        if (clickedBlock == null || !Tag.RAILS.isTagged(clickedBlock.getType())) return;

        var spawnLocation = clickedBlock.getLocation().add(0.5, 0.0, 0.5);

        Minecart minecart = clickedBlock.getWorld().spawn(spawnLocation, Minecart.class);

        player.getPersistentDataContainer().set(userFlagKey, PersistentDataType.BYTE, (byte) 1);

        minecart.addPassenger(player);
        event.setCancelled(true);
    }

    @EventHandler
    public void onVehicleExit(VehicleExitEvent event) {
        if (!(event.getVehicle() instanceof Minecart minecart) || !(event.getExited() instanceof Player player)) return;

        if (player.getPersistentDataContainer().has(userFlagKey, PersistentDataType.BYTE)) {
            minecart.remove();

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline() && !player.isInsideVehicle()) {
                    player.getPersistentDataContainer().remove(userFlagKey);
                }
            }, 10L);
        }
    }
}