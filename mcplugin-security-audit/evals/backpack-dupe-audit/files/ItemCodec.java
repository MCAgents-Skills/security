package dev.example.vault;

import java.io.*;
import java.util.Base64;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.*;

final class ItemCodec {

    static String encode(ItemStack[] items) {
        try (var bytes = new ByteArrayOutputStream(); var out = new BukkitObjectOutputStream(bytes)) {
            out.writeInt(items.length);
            for (ItemStack item : items) {
                out.writeObject(item);
            }
            out.flush();
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static ItemStack[] decode(String contents) {
        try (var in = new BukkitObjectInputStream(new ByteArrayInputStream(Base64.getDecoder().decode(contents)))) {
            ItemStack[] items = new ItemStack[in.readInt()];
            for (int i = 0; i < items.length; i++) {
                items[i] = (ItemStack) in.readObject();
            }
            return items;
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException(e);
        }
    }
}
