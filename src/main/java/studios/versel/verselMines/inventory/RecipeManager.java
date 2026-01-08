package studios.versel.verselMines.inventory;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;
import studios.versel.verselMines.VerselMines;

import java.io.File;
import java.util.ArrayList;

public class RecipeManager {
    private static final RecipeManager INSTANCE = new RecipeManager();

    public static RecipeManager getInstance() {
        return INSTANCE;
    }

    private final ArrayList<Recipe> recipes;

    private RecipeManager() {
        recipes = new ArrayList<>();

        reload();
    }

    public void reload() {
        recipes.clear();
        try {
            File recipesFile = new File(VerselMines.getInstance().getDataFolder(), "recipes.yml");
            YamlConfiguration config = YamlConfiguration.loadConfiguration(recipesFile);
            for (String key : config.getKeys(false)) {
                recipes.add(Recipe.fromConfig(config.getConfigurationSection(key)));
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private boolean itemEquals(@Nullable ItemStack a, @Nullable ItemStack b) {
        if (a == null && b == null) return true;
        if (a == null) return false;
        if (b == null) return false;
//        System.out.println("A: " + a);
//        System.out.println("B: " + b);
        return a.equals(b);
    }

    public ItemStack matchRecipe(CustomCraftingInventory customCraftingInventory) {
        Inventory inventory = customCraftingInventory.getInventory();
        for (Recipe recipe : recipes) {
            if (itemEquals(inventory.getItem(10), recipe.getInput(0)) &&
                    itemEquals(inventory.getItem(11), recipe.getInput(1)) &&
                    itemEquals(inventory.getItem(12), recipe.getInput(2)) &&
                    itemEquals(inventory.getItem(19), recipe.getInput(3)) &&
                    itemEquals(inventory.getItem(20), recipe.getInput(4)) &&
                    itemEquals(inventory.getItem(21), recipe.getInput(5)) &&
                    itemEquals(inventory.getItem(28), recipe.getInput(6)) &&
                    itemEquals(inventory.getItem(29), recipe.getInput(7)) &&
                    itemEquals(inventory.getItem(30), recipe.getInput(8))) {
                return recipe.getOutput();
            }
        }
        return null;
    }

    public ArrayList<Recipe> getRecipes() {
        return recipes;
    }
}
