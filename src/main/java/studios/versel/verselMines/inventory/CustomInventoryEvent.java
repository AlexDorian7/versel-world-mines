package studios.versel.verselMines.inventory;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import studios.versel.verselMines.VerselMines;

public class CustomInventoryEvent implements Listener {

    public static boolean isBorder(int slot) {
        return !(slot == 10 || slot == 11 || slot == 12 || slot == 19 || slot == 20 || slot == 21 || slot == 24 || slot == 28 || slot == 29 || slot == 30);
    }

    public static boolean isOutput(int slot) {
        return slot == 24;
    }

    public static boolean isInput(int slot) {
        return !isBorder(slot) && !isOutput(slot);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory inventory = event.getInventory();
        // Check if the holder is our MyInventory,
        if ((inventory.getHolder(false) instanceof CustomRecipeInventory customRecipeInventory)) {
            // Custom Recipe Inventory... cancel event
            if (event.getSlot() == 36)
                customRecipeInventory.previousRecipe();
            if (event.getSlot() == 44)
                customRecipeInventory.nextRecipe();
            event.setCancelled(true);
            return;
        }
        // if yes, use instanceof pattern matching to store it in a variable immediately.
        if (!(inventory.getHolder(false) instanceof CustomCraftingInventory customCraftingInventory)) {
            // It's not our inventory, ignore it.
            return;
        }

        int slot = event.getSlot();
        if (isBorder(slot) && event.getClickedInventory() == inventory) {
            event.setCancelled(true);
            return;
        }
        if (slot == 24 && event.getCurrentItem() == null) {
            event.setCancelled(true);
            return;
        }

        // TEST CODE
//        if (event.getCurrentItem() != null) {
//            VerselMines.getInstance().getConfig().set("test.itemStack", event.getCurrentItem());
//            try {
//                VerselMines.getInstance().getConfig().save(new File(VerselMines.getInstance().getDataFolder(), "config.yml"));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        }

        if (isInput(slot)) {
            VerselMines.getInstance().getServer().getScheduler().runTaskLater(VerselMines.getInstance(),  customCraftingInventory, 1);
        }
        if (isOutput(slot) && event.getClickedInventory() == inventory && event.getCurrentItem() != null) {
            // Picked up output item
            // clear input
            inventory.setItem(10, null);
            inventory.setItem(11, null);
            inventory.setItem(12, null);

            inventory.setItem(19, null);
            inventory.setItem(20, null);
            inventory.setItem(21, null);

            inventory.setItem(28, null);
            inventory.setItem(29, null);
            inventory.setItem(30, null);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInventoryClick(InventoryCloseEvent event) {
        Inventory inventory = event.getInventory();
        // Check if the holder is our MyInventory,
        // if yes, use instanceof pattern matching to store it in a variable immediately.
        if (!(inventory.getHolder(false) instanceof CustomCraftingInventory customCraftingInventory)) {
            // It's not our inventory, ignore it.
            return;
        }
        System.out.println("HI");

        if (!(event.getPlayer() instanceof Player player)) return;
        System.out.println("HI 2");
        if (inventory.getItem(10) instanceof ItemStack stack1) player.dropItem(stack1);
        if (inventory.getItem(11) instanceof ItemStack stack2) player.dropItem(stack2);
        if (inventory.getItem(12) instanceof ItemStack stack3) player.dropItem(stack3);

        if (inventory.getItem(19) instanceof ItemStack stack4) player.dropItem(stack4);
        if (inventory.getItem(20) instanceof ItemStack stack5) player.dropItem(stack5);
        if (inventory.getItem(21) instanceof ItemStack stack6) player.dropItem(stack6);

        if (inventory.getItem(28) instanceof ItemStack stack7) player.dropItem(stack7);
        if (inventory.getItem(29) instanceof ItemStack stack8) player.dropItem(stack8);
        if (inventory.getItem(30) instanceof ItemStack stack9) player.dropItem(stack9);
    }
}
