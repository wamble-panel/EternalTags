package dev.oribuin.eternaltags.gui;

import dev.triumphteam.gui.guis.BaseGui;
import dev.triumphteam.gui.guis.GuiListener;
import dev.triumphteam.gui.guis.InteractionModifierListener;
import dev.triumphteam.gui.guis.PatchedGuiListener;
import dev.triumphteam.gui.guis.PatchedInteractionModifierListener;
import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredListener;

// Swaps triumph-gui's GuiListener / InteractionModifierListener for snapshot-free
// equivalents. The upstream listeners call Inventory#getHolder() on every inventory
// open/click/drag, which forces a full BlockState snapshot (NBT decode of every item
// and component) for any vanilla container — chest opens were the dominant tick cost.
public final class GuiListenerPatch {

    private static boolean installed = false;

    private GuiListenerPatch() {}

    public static void install(Plugin plugin) {
        if (installed) return;
        installed = true;

        // Force triumph-gui's static init so its listeners are registered before we replace them.
        try {
            Class.forName(BaseGui.class.getName(), true, BaseGui.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            return;
        }

        for (HandlerList list : HandlerList.getHandlerLists()) {
            for (RegisteredListener reg : list.getRegisteredListeners()) {
                Listener l = reg.getListener();
                if (l instanceof GuiListener || l instanceof InteractionModifierListener) {
                    list.unregister(l);
                }
            }
        }

        Bukkit.getPluginManager().registerEvents(new PatchedGuiListener(), plugin);
        Bukkit.getPluginManager().registerEvents(new PatchedInteractionModifierListener(), plugin);
    }
}
