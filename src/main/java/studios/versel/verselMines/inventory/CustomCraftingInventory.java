package studios.versel.verselMines.inventory;

import io.papermc.paper.datacomponent.DataComponentTypes;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import studios.versel.verselMines.VerselMines;

public class CustomCraftingInventory implements InventoryHolder, Listener, Runnable {

    private final Inventory inventory;

    @SuppressWarnings("UnstableApiUsage")
    public CustomCraftingInventory(VerselMines plugin) {
        this.inventory = plugin.getServer().createInventory(this, 45, MiniMessage.miniMessage().deserialize("<white><font:versel:screens> C</font></white>"));
        ItemStack warning = ItemStack.of(Material.YELLOW_STAINED_GLASS_PANE, 1);
        warning.setData(DataComponentTypes.CUSTOM_NAME, MiniMessage.miniMessage().deserialize("<yellow>WARNING: Any items left in GUI will be dropped when the GUI is closed!</yellow>"));
        warning.setData(DataComponentTypes.ITEM_MODEL, Key.key("versel:empty"));
        this.inventory.setItem(0, warning);
        for (int i = 1; i < 45; i++) {
            if (CustomInventoryEvent.isBorder(i)) {
                ItemStack pane;
                if (i == 22 || i == 23) {
                    pane = ItemStack.of(Material.GRAY_STAINED_GLASS_PANE, 1);
                } else {
                    pane = ItemStack.of(Material.BLACK_STAINED_GLASS_PANE, 1);
                }
                pane.setData(DataComponentTypes.CUSTOM_NAME, Component.empty());
                pane.setData(DataComponentTypes.ITEM_MODEL, Key.key("versel:empty"));
                this.inventory.setItem(i, pane);
            }
        }
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public void attemptCraft() {
        this.inventory.setItem(24, RecipeManager.getInstance().matchRecipe(this));
    }

    @Override
    public void run() {
        this.attemptCraft();
    }
}
