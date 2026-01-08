package studios.versel.verselMines.mines;

import org.bukkit.Material;

public class MineBlock {
    public double weight;
    public Material material;

    public MineBlock(double weight, Material material) {
        this.weight = weight;
        this.material = material;
    }
}
