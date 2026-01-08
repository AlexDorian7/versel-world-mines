package studios.versel.verselMines;

import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemAttributeModifiers;
import io.papermc.paper.datacomponent.item.Tool;
import io.papermc.paper.datacomponent.item.attribute.AttributeModifierDisplay;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.Block;
import org.bukkit.block.BlockType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import studios.versel.verselMines.mines.Mine;
import studios.versel.verselMines.mines.MineBlock;
import studios.versel.verselMines.mines.MineManager;

import java.util.Collection;
import java.util.Random;

public class BreakBlockEvent implements Listener {

    @SuppressWarnings("UnstableApiUsage")
    private boolean shouldDrop(@Nullable ItemStack tool, @NotNull Block block) {
        if (tool == null) return false;
        Tool toolComponent = tool.getData(DataComponentTypes.TOOL);
        if (toolComponent == null) return false;
        for (Tool.Rule rule : toolComponent.rules()) {
            if (Boolean.FALSE.equals(rule.correctForDrops().toBoolean())) continue;
            if (rule.blocks().resolve(VerselMines.getInstance().getServer().getRegistry(BlockType.class)).contains(block.getType().asBlockType())) return true;
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onBlockBreak(BlockBreakEvent event) {
        Mine mine = MineManager.getInstance().getContainingMine(event.getBlock().getLocation());
        if (mine == null) return;
        if (mine.isOnlyMineValidBlocks() && !event.getPlayer().hasPermission("verselmines.bypassBreakRestrictions")) {
            boolean flag = false;
            for (MineBlock mineBlock : mine.getMineBlocks()) {
                if (mineBlock.material.equals(event.getBlock().getType())) {
                    flag = true;
                    break;
                }
            }
            if (!flag) {
                event.setCancelled(true);
                return;
            }
        }
        if (!event.getPlayer().hasPermission("verselmines.bypassReplaceRestrictions"))
            VerselMines.getInstance().getServer().getScheduler().runTaskLater(VerselMines.getInstance(),  () -> mine.getWorld().setBlockData(event.getBlock().getLocation(), mine.getReplacer().createBlockData()), 1); // set proper replacer

        if (event.getPlayer().hasPermission("verselmines.autocollect")) {
            event.setDropItems(false);

            Collection<ItemStack> drops;
            if (mine.getCustomLoot(event.getBlock().getType()) != null) {
                if (!shouldDrop(event.getPlayer().getInventory().getItemInMainHand(), event.getBlock())) return;
                drops = mine.getCustomLoot(event.getBlock().getType()).populateLoot(new Random(), new LootContext.Builder(Location.FINE_ZERO.toLocation(event.getBlock().getWorld()))
                        .killer(event.getPlayer())
                        .luck(event.getPlayer().getAttribute(Attribute.LUCK) == null ? 0 : (float) event.getPlayer().getAttribute(Attribute.LUCK).getValue()).build());
            } else {
                drops = event.getBlock().getDrops(event.getPlayer().getInventory().getItemInMainHand());
            }
            event.getPlayer().give(drops);
        } else if (mine.getCustomLoot(event.getBlock().getType()) != null) {
            event.setDropItems(false);
            if (!shouldDrop(event.getPlayer().getInventory().getItemInMainHand(), event.getBlock())) return;
            Collection<ItemStack> drops = mine.getCustomLoot(event.getBlock().getType()).populateLoot(new Random(), new LootContext.Builder(Location.FINE_ZERO.toLocation(event.getBlock().getWorld()))
                    .killer(event.getPlayer())
                    .luck(event.getPlayer().getAttribute(Attribute.LUCK) == null ? 0 : (float) event.getPlayer().getAttribute(Attribute.LUCK).getValue()).build());
            for (ItemStack drop : drops) {
                event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), drop);
            }
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    private void removeModifier(ItemStack tool) {
        try {
            if (tool.hasData(DataComponentTypes.TOOL) && tool.hasData(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
                ItemAttributeModifiers modifiers = tool.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS);
                ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.itemAttributes();
                for (int i=0; i<modifiers.modifiers().size(); i++) {
                    ItemAttributeModifiers.Entry modifier = modifiers.modifiers().get(i);
                    if (!(modifier.attribute().equals(Attribute.BLOCK_BREAK_SPEED) && modifier.modifier().getName().equals("versel_mine_modifier"))) {
                        builder.addModifier(modifier.attribute(), modifier.modifier());
                    }
                }
                tool.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
            }
        } catch (Exception e) {
            // Do Nothing
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    private void addModifier(ItemStack tool, double amount, Player player) {
        try {
            if (tool.hasData(DataComponentTypes.TOOL) && tool.hasData(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
                ItemAttributeModifiers modifiers = tool.getData(DataComponentTypes.ATTRIBUTE_MODIFIERS);
                ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.itemAttributes();
                for (int i=0; i<modifiers.modifiers().size(); i++) {
                    ItemAttributeModifiers.Entry modifier = modifiers.modifiers().get(i);
                    if (!(modifier.attribute().equals(Attribute.BLOCK_BREAK_SPEED) && modifier.modifier().getName().equals("versel_mine_modifier"))) {
                        builder.addModifier(modifier.attribute(), modifier.modifier());
                    }
                }
                builder.addModifier(Attribute.BLOCK_BREAK_SPEED, new AttributeModifier(NamespacedKey.fromString("versel_mine_modifier"), amount, AttributeModifier.Operation.MULTIPLY_SCALAR_1), player.hasPermission("verselmines.showHardnessPercent") ? AttributeModifierDisplay.reset() : AttributeModifierDisplay.hidden());
                tool.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build());
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getAction().isRightClick()) return;
        if (event.getClickedBlock() == null) return;
        Mine mine = MineManager.getInstance().getContainingMine(event.getClickedBlock().getLocation());
        ItemStack tool = event.getItem();
        if (mine == null) {
            removeModifier(tool);
            return;
        }
        double computedDepth = 1 - ((double) (event.getClickedBlock().getLocation().getBlockY() - mine.getMinBound().getBlockY()) / Math.max(mine.getMaxBound().getBlockY()-mine.getMinBound().getBlockY(), 1D));
        float computedHardness = (float) computedDepth * (mine.getMaxHardness() - mine.getMinHardness()) + mine.getMinHardness();
        addModifier(tool, Math.max(-computedHardness - mine.getHardnessMultiplier(event.getClickedBlock().getType()), -0.99), event.getPlayer());
    }
}
