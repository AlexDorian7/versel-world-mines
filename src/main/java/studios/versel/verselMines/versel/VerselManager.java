package studios.versel.verselMines.versel;

import me.libraryaddict.disguise.DisguiseAPI;
import me.libraryaddict.disguise.disguisetypes.Disguise;
import me.libraryaddict.disguise.disguisetypes.DisguiseType;
import me.libraryaddict.disguise.disguisetypes.FlagWatcher;
import me.libraryaddict.disguise.disguisetypes.MobDisguise;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.InvocationTargetException;
import java.util.UUID;

public class VerselManager implements Listener {

    private static Disguise makeVerselDisguise(@NotNull Player player) {
        Mannequin mannequin = (Mannequin) Bukkit.getEntityFactory().createEntitySnapshot("{id:\"minecraft:mannequin\",profile:{texture:\"versel:skin/versel\",cape:\"versel:skin/versel_cape\",elytra:\"versel:skin/versel_cape\",model:\"wide\"}}").createEntity(player.getLocation());
        //Disguise disguise = DisguiseAPI.constructDisguise(mannequin, false, false);
        MobDisguise disguise = new MobDisguise(DisguiseType.MANNEQUIN);
        try {
            disguise.setWatcher(disguise.getType().getWatcherClass().getConstructor(Disguise.class).newInstance(disguise));
        } catch (Exception e) {
            e.printStackTrace();
        }
        DisguiseAPI.disguiseToAll(player, disguise);
        return disguise;
    }

    @EventHandler
    public void playerJoinEvent(PlayerJoinEvent event) {
        if (event.getPlayer().getUniqueId().equals(UUID.fromString("e5878e7a-6d32-44f4-ada7-7bc8593e4db2"))) {
            Disguise disguise = makeVerselDisguise(event.getPlayer());
        }
    }
}
