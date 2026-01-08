package studios.versel.verselMines.mines;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.Nullable;
import studios.versel.verselMines.VerselMines;

import java.io.File;
import java.util.HashMap;
import java.util.Objects;

public class MineManager {
    private static MineManager INSTANCE;
    private final VerselMines plugin;
    private final HashMap<String, Mine> mines;


    public static void createInstance(VerselMines plugin) {
        INSTANCE = new MineManager(plugin);
    }



    private MineManager(VerselMines plugin) {
        this.plugin = plugin;
        this.mines = new HashMap<>();
        reload();
    }

    public void reload() {
        mines.clear();
        File minesDir = new File(plugin.getDataFolder(), "mines");
        if (!minesDir.isDirectory()) {
            throw new IllegalStateException("Mines is not a directory!");
        }
        for (File mineFile : Objects.requireNonNull(minesDir.listFiles())) {
            YamlConfiguration configuration = YamlConfiguration.loadConfiguration(mineFile);
            Mine mine = Mine.fromConfig(configuration, mineFile);
            if (mines.containsKey(mine.getId())) {
                throw new IllegalStateException("Mine id " + mine.getId() + " is already in use!");
            }
            mines.put(mine.getId(), mine);
        }

    }

    public @Nullable Mine getContainingMine(Location location) {
        for (Mine mine : mines.values()) {
            if (location.getWorld() == mine.getWorld() &&
                    location.getBlockX() >= mine.getMinBound().getBlockX() && location.getBlockX() <= mine.getMaxBound().getBlockX() &&
                    location.getBlockY() >= mine.getMinBound().getBlockY() && location.getBlockY() <= mine.getMaxBound().getBlockY() &&
                    location.getBlockZ() >= mine.getMinBound().getBlockZ() && location.getBlockZ() <= mine.getMaxBound().getBlockZ()) {
                return mine;
            }
        }
        return null;
    }

    public static MineManager getInstance() {
        return INSTANCE;
    }

    public HashMap<String, Mine> getMines() {
        return mines;
    }
}
