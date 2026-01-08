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

public class CustomRecipeInventory implements InventoryHolder, Listener {

    private final Inventory inventory;

    private int recipeIndex;

    @SuppressWarnings("UnstableApiUsage")
    public CustomRecipeInventory() {
        this.inventory = VerselMines.getInstance().getServer().createInventory(this, 45, MiniMessage.miniMessage().deserialize("<white><font:versel:screens> R                     </font></white><green>Recipe Viewer</green>"));
        for (int i = 0; i < 45; i++) {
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
        setRecipeIndex(0);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    public int getRecipeIndex() {
        return recipeIndex;
    }

    public void setRecipeIndex(int recipeIndex) {
        this.recipeIndex = recipeIndex;
        try {
            Recipe recipe = RecipeManager.getInstance().getRecipes().get(recipeIndex);
            this.inventory.setItem(10, recipe.getInput(0));
            this.inventory.setItem(11, recipe.getInput(1));
            this.inventory.setItem(12, recipe.getInput(2));

            this.inventory.setItem(19, recipe.getInput(3));
            this.inventory.setItem(20, recipe.getInput(4));
            this.inventory.setItem(21, recipe.getInput(5));

            this.inventory.setItem(28, recipe.getInput(6));
            this.inventory.setItem(29, recipe.getInput(7));
            this.inventory.setItem(30, recipe.getInput(8));

            this.inventory.setItem(24, recipe.getOutput());
        } catch (IndexOutOfBoundsException e) {
            // Show Error
        }
    }

    public void nextRecipe() {
        if (recipeIndex+1 >= RecipeManager.getInstance().getRecipes().size()) {
            setRecipeIndex(0);
        } else {
            setRecipeIndex(recipeIndex+1);
        }
    }

    public void previousRecipe() {
        if (recipeIndex-1 < 0) {
            setRecipeIndex(RecipeManager.getInstance().getRecipes().size()-1);
        } else {
            setRecipeIndex(recipeIndex-1);
        }
    }
}
