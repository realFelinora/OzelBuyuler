package dev.felinora.ozelbuyuler;

import org.bukkit.Chunk;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Levelled;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.EntityBlockFormEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Lav kaynağını kısa süreliğine magmaya çevirir. Magma toplanamaz, itilemez, süresi dolunca lava döner. */
final class LavYuruyusu implements Listener {
    private final OzelBuyuler e;
    private final Map<Block, Integer> gecici = new HashMap<>(); // blok -> lava döneceği tick

    LavYuruyusu(OzelBuyuler e) {
        this.e = e;
        e.getServer().getScheduler().runTaskTimer(e, this::tik, 5, 5);
    }

    private int seviye(Player p) {
        return e.seviye(Buyu.LAV_YURUYUSU, p.getInventory().getBoots(), p);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void yuru(PlayerMoveEvent o) {
        if (o.hasChangedBlock()) dondur(o.getPlayer(), o.getTo().getBlock());
    }

    private void dondur(Player p, Block ayak) {
        if (p.isFlying() || p.isGliding() || p.isInsideVehicle()) return;
        int s = seviye(p);
        if (s == 0) return;
        int r = 1 + s, biter = e.getServer().getCurrentTick() + sure();
        boolean yeni = false;
        for (int dy = 1; dy <= 3; dy++) { // zıplayınca da altına yetişsin
            for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
                if (x * x + z * z > r * r + 1) continue;
                Block b = ayak.getRelative(x, -dy, z);
                if (gecici.containsKey(b)) {
                    gecici.put(b, biter);
                    continue;
                }
                if (b.getType() != Material.LAVA || ((Levelled) b.getBlockData()).getLevel() != 0
                        || !b.getRelative(0, 1, 0).getType().isAir()) continue;
                BlockState hal = b.getState();
                hal.setType(Material.MAGMA_BLOCK);
                if (!new EntityBlockFormEvent(p, b, hal).callEvent()) continue; // koruma eklentisi izin vermedi
                b.setType(Material.MAGMA_BLOCK, false);
                gecici.put(b, biter);
                yeni = true;
            }
            if (!ayak.getRelative(0, -dy, 0).isPassable()) break;
        }
        if (yeni) p.getWorld().playSound(p.getLocation(), Sound.BLOCK_LAVA_EXTINGUISH, .3f, 1.4f);
    }

    private int sure() {
        return Math.max(10, (int) (e.sayi(Buyu.LAV_YURUYUSU, "sure") * 20));
    }

    private void tik() {
        if (gecici.isEmpty()) return;
        for (Player p : e.getServer().getOnlinePlayers()) dondur(p, p.getLocation().getBlock()); // duran oyuncu batmasın
        int simdi = e.getServer().getCurrentTick();
        gecici.entrySet().removeIf(g -> {
            if (g.getValue() > simdi) return false;
            geriAl(g.getKey());
            return true;
        });
    }

    private static void geriAl(Block b) {
        if (b.getType() != Material.MAGMA_BLOCK) return;
        b.setType(Material.LAVA, false);
        b.getWorld().spawnParticle(Particle.LAVA, b.getLocation().add(.5, 1, .5), 1);
    }

    void hepsiniGeriAl() {
        gecici.keySet().forEach(LavYuruyusu::geriAl);
        gecici.clear();
    }

    @EventHandler
    void bosalt(ChunkUnloadEvent o) {
        if (gecici.isEmpty()) return;
        Chunk c = o.getChunk();
        gecici.keySet().removeIf(b -> {
            if (b.getWorld() != c.getWorld() || b.getX() >> 4 != c.getX() || b.getZ() >> 4 != c.getZ()) return false;
            geriAl(b);
            return true;
        });
    }

    @EventHandler(ignoreCancelled = true)
    void yanma(EntityDamageEvent o) {
        if (o.getCause() == EntityDamageEvent.DamageCause.HOT_FLOOR && o.getEntity() instanceof Player p && seviye(p) > 0) o.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    void kir(BlockBreakEvent o) {
        if (gecici.containsKey(o.getBlock())) o.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    void degistir(EntityChangeBlockEvent o) {
        if (gecici.containsKey(o.getBlock())) o.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    void patlama(EntityExplodeEvent o) {
        o.blockList().removeIf(gecici::containsKey);
    }

    @EventHandler(ignoreCancelled = true)
    void patlama(BlockExplodeEvent o) {
        o.blockList().removeIf(gecici::containsKey);
    }

    @EventHandler(ignoreCancelled = true)
    void piston(BlockPistonExtendEvent o) {
        piston(o, o.getBlocks());
    }

    @EventHandler(ignoreCancelled = true)
    void piston(BlockPistonRetractEvent o) {
        piston(o, o.getBlocks());
    }

    private void piston(Cancellable o, List<Block> bloklar) {
        if (bloklar.stream().anyMatch(gecici::containsKey)) o.setCancelled(true);
    }
}
