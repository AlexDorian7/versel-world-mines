package studios.versel.verselMines.mines;

import org.bukkit.*;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.loot.LootTable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class Mine {
    private Location minBound;
    private Location maxBound;
    private World world;
    private String name;
    private String id;

    private float minHardness;
    private float maxHardness;

    private boolean onlyMineValidBlocks;

    private boolean teleport;

    private YamlConfiguration saveData;
    private File savePath;

    private final HashMap<Material, Double> hardness_mults;
    private final HashMap<Material, LootTable> lootTables;

    private final ArrayList<MineBlock> mineBlocks;
    private  Material replacer;

    public Mine(Location minBound, Location maxBound, String name, World world, String id, float minHardness, float maxHardness, boolean onlyMineValidBlocks, boolean teleport, YamlConfiguration saveData, File savePath, ArrayList<MineBlock> mineBlocks, Material replacer) {
        this.minBound = minBound;
        this.maxBound = maxBound;
        this.world = world;
        this.name = name;
        this.id = id;
        this.minHardness = minHardness;
        this.maxHardness = maxHardness;
        this.onlyMineValidBlocks = onlyMineValidBlocks;
        this.teleport = teleport;
        this.saveData = saveData;
        this.savePath = savePath;
        this.mineBlocks = mineBlocks;
        this.replacer = replacer;
        hardness_mults = new HashMap<>();
        lootTables = new HashMap<>();
    }

    public Location getMinBound() {
        return minBound;
    }

    public void setMinBound(Location minBound) {
        this.minBound = minBound;
    }

    public Location getMaxBound() {
        return maxBound;
    }

    public void setMaxBound(Location maxBound) {
        this.maxBound = maxBound;
    }

    public ArrayList<MineBlock> getMineBlocks() {
        return mineBlocks;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BlockData pickBlock() {
        double total = 0;
        for (MineBlock mineBlock : mineBlocks) {
            total += mineBlock.weight;
        }
        double rn = Math.random()*total;
        for (MineBlock mineBlock : mineBlocks) {
            if (rn < mineBlock.weight) {
                return mineBlock.material.createBlockData();
            } else {
                rn -= mineBlock.weight;
            }
        }
        // Don't think it is possible to reach here
        return Material.AIR.createBlockData();
    }

    public void generate() {
        if (this.isTeleport()) {
            for (Player player : world.getPlayers()) {
                if (player.getX() >= minBound.x() && player.getX() <= maxBound.x()+1 &&
                        player.getY() >= minBound.y() && player.getY() <= maxBound.y()+1 &&
                        player.getZ() >= minBound.z() && player.getZ() <= maxBound.z()+1) {
                    player.teleport(new Location(world, player.getX(), maxBound.y()+1, player.getZ(), player.getYaw(), player.getPitch()));
                }

            }
        }

        for (int x=minBound.getBlockX(); x <= maxBound.getBlockX(); x++) {
            for (int y=minBound.getBlockY(); y <= maxBound.getBlockY(); y++) {
                for (int z=minBound.getBlockZ(); z <= maxBound.getBlockZ(); z++) {
                    if (world.getBlockAt(x, y, z).getType().equals(replacer)) {
                        world.setBlockData(x, y, z, pickBlock());
                    }
                }
            }
        }
    }

    public World getWorld() {
        return world;
    }

    public void setWorld(World world) {
        this.world = world;
    }

    public YamlConfiguration getSaveData() {
        return saveData;
    }

    public File getSavePath() {
        return savePath;
    }

    public static Mine fromConfig(YamlConfiguration config, File file) {
        ArrayList<MineBlock> blocks = new ArrayList<>();
        for (String s : config.getStringList("mine.blocks")) {
            String[] split = s.split(" ");
            if (split.length != 2) {
                throw new IllegalArgumentException("Mine block not in the format [block] [weight]");
            }
            Material material = Material.matchMaterial(split[0]);
            double weight = Double.parseDouble(split[1]);
            blocks.add(new MineBlock(weight, material));
        }
        if (!config.getLocation("mine.maxBound").getWorld().equals(config.getLocation("mine.minBound").getWorld())) {
            System.out.println("Locations do not share a common world! using world from maxBound!");
        }
        Material replacer = Material.matchMaterial(config.getString("mine.replacer") == null ? "air" : config.getString("mine.replacer"));
        if (replacer == null) replacer = Material.AIR;
        Mine mine =  new Mine(config.getLocation("mine.minBound"), config.getLocation("mine.maxBound"), config.getString("mine.name"), config.getLocation("mine.maxBound").getWorld(), config.getString("mine.id"), (float) config.getDouble("mine.minHardness"), (float) config.getDouble("mine.maxHardness"), config.getBoolean("mine.onlyMineValidBlocks"), config.getBoolean("mine.teleport"), config, file, blocks, replacer);

        try {
            ConfigurationSection blockHardnessMultipliers = config.getConfigurationSection("mine.blockHardnessMultipliers");
            for (String blockHardnessMultiplier : Objects.requireNonNull(blockHardnessMultipliers).getKeys(true)) {
                Material material = Material.matchMaterial(blockHardnessMultiplier);
                if (material == null) continue;
                mine.hardness_mults.put(material, blockHardnessMultipliers.getDouble(blockHardnessMultiplier));

            }
        } catch (Exception e) {
            // Do nothing
        }

        try {
            ConfigurationSection lootKeys = config.getConfigurationSection("mine.customLootTables");
            for (String materialKey : Objects.requireNonNull(lootKeys).getKeys(true)) {
                System.out.println(materialKey);
                Material material = Material.matchMaterial(materialKey);
                System.out.println(material);

                if (material == null) continue;
                String lootKey = lootKeys.getString(materialKey);
                System.out.println(lootKey);
                mine.lootTables.put(material, Bukkit.getLootTable(NamespacedKey.fromString(lootKey)));

            }
        } catch (Exception e) {
            // Do nothing

            // Most likely this loot table does not exist
        }

        return mine;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public float getMinHardness() {
        return minHardness;
    }

    public void setMinHardness(float minHardness) {
        this.minHardness = minHardness;
    }

    public float getMaxHardness() {
        return maxHardness;
    }

    public void setMaxHardness(float maxHardness) {
        this.maxHardness = maxHardness;
    }

    public double getHardnessMultiplier(Material material) {
        if (hardness_mults.containsKey(material)) {
            return hardness_mults.get(material);
        }
        return 0;
    }

    public @Nullable LootTable getCustomLoot(@NotNull Material material) {
        return lootTables.get(material);
    }

    public boolean isOnlyMineValidBlocks() {
        return onlyMineValidBlocks;
    }

    public void setOnlyMineValidBlocks(boolean onlyMineValidBlocks) {
        this.onlyMineValidBlocks = onlyMineValidBlocks;
    }

    public Material getReplacer() {
        return replacer;
    }

    public void setReplacer(Material replacer) {
        this.replacer = replacer;
    }

    public boolean isTeleport() {
        return teleport;
    }

    public void setTeleport(boolean teleport) {
        this.teleport = teleport;
    }
}
