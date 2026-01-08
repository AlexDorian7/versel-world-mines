package studios.versel.verselMines;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import studios.versel.verselMines.inventory.CustomInventoryEvent;
import studios.versel.verselMines.inventory.RecipeManager;
import studios.versel.verselMines.mines.MineManager;
import studios.versel.verselMines.versel.VerselManager;

public final class VerselMines extends JavaPlugin {

    private static VerselMines INSTANCE;

    private static Economy econ = null;

    public static VerselMines getInstance() {
        return INSTANCE;
    }

    @Override
    public void onEnable() {
        INSTANCE = this;
        // Plugin startup logic
        // Save default config
        saveDefaultConfig();
        saveResource("mines/example_mine.yml", false);
        saveResource("recipes.yml", false);
        saveResource("prices.yml", false);

        MineManager.createInstance(this);
        RecipeManager.getInstance(); // Actually load the Recipe Manager class.

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, commands -> {
            commands.registrar().register(PluginCommands.MINE_CMD);
            commands.registrar().register(PluginCommands.CRAFT_CMD);
            commands.registrar().register(PluginCommands.RECIPE_CMD);
            commands.registrar().register(PluginCommands.SELL_ALL_CMD);
        });
        getServer().getPluginManager().registerEvents(new BreakBlockEvent(), this);
        getServer().getPluginManager().registerEvents(new CustomInventoryEvent(), this);
        getServer().getPluginManager().registerEvents(new VerselManager(), this);

        if (!setupEconomy()) {
            getLogger().warning("Vault Plugin Not Found!!!!!");
        }
        //noinspection ResultOfMethodCallIgnored
        PriceManager.getInstance(); // Load the class
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }

    private boolean setupEconomy() {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().info("Vault Plugin Not Found");
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            getLogger().info("Economy Service Provider Not Found");
            return false;
        }
        econ = rsp.getProvider();
        return econ != null;
    }

    public static @Nullable Economy getEconomy() {
        return econ;
    }
}
