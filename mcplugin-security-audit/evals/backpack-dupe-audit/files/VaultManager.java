package dev.example.vault;

import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.logging.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;
import org.bukkit.inventory.*;
import org.bukkit.plugin.Plugin;

/** A personal vault of 54 slots. The MySQL table is shared by all servers of the network. */
public final class VaultManager implements Listener {

    private static final String TABLE = "vaults"; // (uuid CHAR(36) PRIMARY KEY, contents MEDIUMTEXT)

    private final Map<UUID, Inventory> open = new ConcurrentHashMap<>();
    private final ExecutorService storage = Executors.newFixedThreadPool(4);
    private final Plugin plugin;
    private final Connections connections;

    public VaultManager(Plugin plugin, Connections connections) {
        this.plugin = plugin;
        this.connections = connections;
    }

    public void open(Player player) {
        UUID id = player.getUniqueId();
        storage.execute(() -> {
            ItemStack[] items = load(id);
            Bukkit.getScheduler().runTask(plugin, () -> {
                Inventory vault = Bukkit.createInventory(null, 54, "Vault");
                vault.setContents(items);
                open.put(id, vault);
                player.openInventory(vault);
            });
        });
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        Inventory vault = open.remove(id);
        if (vault == null || vault != event.getInventory()) {
            return;
        }
        String contents = ItemCodec.encode(vault.getContents());
        storage.execute(() -> save(id, contents));
    }

    /** Vault blocks drop the vault of their owner when they are blown up. */
    @EventHandler(ignoreCancelled = true)
    public void onExplode(EntityExplodeEvent event) {
        for (var block : event.blockList()) {
            UUID owner = VaultBlocks.ownerOf(block);
            if (owner == null) {
                continue;
            }
            for (ItemStack item : load(owner)) {
                if (item != null) {
                    block.getWorld().dropItemNaturally(block.getLocation(), item);
                }
            }
            storage.execute(() -> save(owner, ItemCodec.encode(new ItemStack[54])));
        }
    }

    private ItemStack[] load(UUID id) {
        try (Connection c = connections.get();
             PreparedStatement s = c.prepareStatement("SELECT contents FROM " + TABLE + " WHERE uuid = ?")) {
            s.setString(1, id.toString());
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? ItemCodec.decode(r.getString(1)) : new ItemStack[54];
            }
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Could not load vault " + id, e);
            return new ItemStack[54];
        }
    }

    private void save(UUID id, String contents) {
        try (Connection c = connections.get();
             PreparedStatement s = c.prepareStatement("REPLACE INTO " + TABLE + " (uuid, contents) VALUES (?, ?)")) {
            s.setString(1, id.toString());
            s.setString(2, contents);
            s.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().log(Level.WARNING, "Could not save vault " + id, e);
        }
    }

    public void stop() {
        storage.shutdown();
    }
}
