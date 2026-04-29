package net.xtzi9859.tempCart;

import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Minecart;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public final class TempCart extends JavaPlugin {
    private NamespacedKey userFlagKey;

    @Override
    public void onEnable() {
        this.userFlagKey = new NamespacedKey(this, "is_using_temp_cart");
        getServer().getPluginManager().registerEvents(new RailInteractListener(this, userFlagKey), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getPersistentDataContainer().has(userFlagKey, PersistentDataType.BYTE)) {
                if (player.getVehicle() instanceof Minecart minecart) {
                    minecart.remove();
                }
            }
            player.getPersistentDataContainer().remove(userFlagKey);
        }
    }
}
