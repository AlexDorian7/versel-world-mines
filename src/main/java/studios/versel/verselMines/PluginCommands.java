package studios.versel.verselMines;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Nullable;
import studios.versel.verselMines.inventory.CustomCraftingInventory;
import studios.versel.verselMines.inventory.CustomRecipeInventory;
import studios.versel.verselMines.inventory.RecipeManager;
import studios.versel.verselMines.mines.MineManager;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;

public class PluginCommands {
    public static final LiteralCommandNode<CommandSourceStack> MINE_CMD = Commands.literal("mine")
            .then(Commands.literal("generate").then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                if (ctx.getSource().getExecutor() != null && !ctx.getSource().getExecutor().hasPermission("verselmines.mine.generate")) return 0;
                String name = ctx.getArgument("name", String.class);
                if (!MineManager.getInstance().getMines().containsKey(name)) {
                    if (ctx.getSource().getExecutor() != null)
                        ctx.getSource().getExecutor().sendMessage(MiniMessage.miniMessage().deserialize("<red>Mine " + MineManager.getInstance().getMines().get(name).getName() + " does not exist!</red>"));
                    return 0;
                }
                MineManager.getInstance().getMines().get(name).generate();
                if (ctx.getSource().getExecutor() != null)
                    ctx.getSource().getExecutor().sendMessage(MiniMessage.miniMessage().deserialize("<green>Mine " + name + " has been generated!</green>"));
                return Command.SINGLE_SUCCESS;
            })))
            .then(Commands.literal("reload").executes(ctx -> {
                if (ctx.getSource().getExecutor() != null && !ctx.getSource().getExecutor().hasPermission("verselmines.mine.reload")) return 0;
                MineManager.getInstance().reload();
                RecipeManager.getInstance().reload();
                PriceManager.getInstance().reload();
                if (ctx.getSource().getExecutor() != null)
                    ctx.getSource().getExecutor().sendMessage(MiniMessage.miniMessage().deserialize("<green>Config reloaded!</green>"));
                return Command.SINGLE_SUCCESS;
            })).then(Commands.literal("bukkityml").executes(ctx -> {
                if (!(ctx.getSource().getExecutor() instanceof Player player)) return 0;
                ItemStack item = player.getInventory().getItemInMainHand();
                VerselMines.getInstance().getConfig().set("bukkityml.itemStack", item);
                try {
                    VerselMines.getInstance().getConfig().save(new File(VerselMines.getInstance().getDataFolder(), "config.yml"));
                } catch (IOException e) {
                    ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<red>Failed to save</red>"));
                    return 0;
                }
                ctx.getSource().getSender().sendMessage(MiniMessage.miniMessage().deserialize("<yellow>Saved to config.yml</yellow>"));
                return Command.SINGLE_SUCCESS;
            })).build();
    public static final LiteralCommandNode<CommandSourceStack> CRAFT_CMD = Commands.literal("ccraft").executes(ctx -> {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) return 0;
        CustomCraftingInventory customCraftingInventory = new CustomCraftingInventory(VerselMines.getInstance());
        player.openInventory(customCraftingInventory.getInventory());
        return Command.SINGLE_SUCCESS;
    }).build();
    public static final LiteralCommandNode<CommandSourceStack> RECIPE_CMD = Commands.literal("crecipes").executes(ctx -> {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) return 0;
        CustomRecipeInventory customRecipeInventory = new CustomRecipeInventory();
        player.openInventory(customRecipeInventory.getInventory());
        return Command.SINGLE_SUCCESS;
    }).build();
    public static final LiteralCommandNode<CommandSourceStack> SELL_ALL_CMD = Commands.literal("sellall").executes(ctx -> {
        Entity executor = ctx.getSource().getExecutor();
        if (!(executor instanceof Player player)) return 0;
        Economy economy = VerselMines.getEconomy();
        if (economy == null) {
            player.sendMessage(MiniMessage.miniMessage().deserialize("<red>Failed to sell! Vault plugin not found!</red>"));
            return 0;
        }
        PlayerInventory inventory = player.getInventory();
        ItemStack[] contents = inventory.getContents();
        for (int i=0; i<contents.length; i++) {
            ItemStack itemStack = contents[i];
            if (itemStack == null) continue;
            if (PriceManager.getInstance().getPrices().containsKey(itemStack.getType())) {
                BigDecimal price = PriceManager.getInstance().getPrices().get(itemStack.getType());
                int amount = itemStack.getAmount();
                BigDecimal total = price.multiply(new BigDecimal(amount));
                player.sendMessage(MiniMessage.miniMessage().deserialize("<green>Selling " + amount + " " + itemStack.getType() + " for " + total + "</green>"));
                EconomyResponse economyResponse = economy.depositPlayer(player.getName(), total.doubleValue());
                if (!economyResponse.transactionSuccess()) {
                    player.sendMessage(economyResponse.errorMessage);
                } else {
                    inventory.clear(i);
                }
            }
        }

        return Command.SINGLE_SUCCESS;
    }).build();
}
