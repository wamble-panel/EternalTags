package dev.triumphteam.gui.guis;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

// Wrapper around Inventory#getHolder(boolean) — the Paper-only overload that skips
// BlockState snapshot creation for vanilla container inventories. Falls back to the
// standard getHolder() on non-Paper servers.
final class HolderResolver {

    private static final MethodHandle GET_HOLDER_NO_SNAPSHOT;

    static {
        MethodHandle handle = null;
        try {
            handle = MethodHandles.publicLookup().findVirtual(
                    Inventory.class,
                    "getHolder",
                    MethodType.methodType(InventoryHolder.class, boolean.class)
            );
        } catch (NoSuchMethodException | IllegalAccessException ignored) {
        }
        GET_HOLDER_NO_SNAPSHOT = handle;
    }

    private HolderResolver() {}

    static InventoryHolder holderOf(final Inventory inventory) {
        if (GET_HOLDER_NO_SNAPSHOT != null) {
            try {
                return (InventoryHolder) GET_HOLDER_NO_SNAPSHOT.invokeExact(inventory, false);
            } catch (Throwable ignored) {
            }
        }
        return inventory.getHolder();
    }
}
