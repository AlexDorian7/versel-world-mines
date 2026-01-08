package studios.versel.verselMines.inventory;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public class Recipe {
    private final ItemStack[] inputs;
    private final ItemStack output;

    public Recipe(ItemStack output) {
        this.output = output;
        inputs = new ItemStack[9];
    }

    public ItemStack getInput(int slot) {
        if (slot < 0 || slot > 8) throw new IllegalArgumentException("slot must be in bounds [0,8]");
        return inputs[slot];
    }

    public static Recipe fromConfig(ConfigurationSection recipeSection) {
        Recipe recipe = new Recipe(recipeSection.getItemStack("result"));
        for (int i=0; i < 9; i++) {
            if (recipeSection.contains("ingredients." + i)) {
                recipe.inputs[i] = recipeSection.getItemStack("ingredients." + i);
            }
        }
        return recipe;
    }

    public ItemStack getOutput() {
        return output;
    }

    @Override
    public String toString() {
        return "Recipe:\n0: " + inputs[0] + "\n1: " + inputs[1] + "\n2: " + inputs[2] + "\n3: " + inputs[3] + "\n4: " + inputs[4] + "\n5: " + inputs[5] + "\n6: " + inputs[6] + "\n7: " + inputs[7] + "\n8: " + inputs[8] + "\nOutput: " + output;
    }
}
