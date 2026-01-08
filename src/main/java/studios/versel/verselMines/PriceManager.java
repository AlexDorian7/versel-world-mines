package studios.versel.verselMines;

import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import studios.versel.verselMines.inventory.Recipe;

import java.io.File;
import java.math.BigDecimal;
import java.util.HashMap;

public class PriceManager {
    private static final PriceManager instance = new PriceManager();

    private final HashMap<Material, BigDecimal> prices;

    private PriceManager() {
        prices = new HashMap<>();
        reload();
    }

    public static PriceManager getInstance() {
        return instance;
    }

    public void reload() {
        prices.clear();
        try {
            File recipesFile = new File(VerselMines.getInstance().getDataFolder(), "prices.yml");
            YamlConfiguration config = YamlConfiguration.loadConfiguration(recipesFile);
            for (String key : config.getKeys(false)) {
                Material material = Material.matchMaterial(key);
                if (material == null) continue;
                String price = config.getString(key);
                if (price == null) price = "0";
                prices.put(material, new BigDecimal(price));
                VerselMines.getInstance().getLogger().info("Registered " + key + " with price " + price);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public HashMap<Material, BigDecimal> getPrices() {
        return prices;
    }
}
