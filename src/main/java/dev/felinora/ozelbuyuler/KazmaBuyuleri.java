package dev.felinora.ozelbuyuler;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.TileState;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

final class KazmaBuyuleri implements Listener {
    private final OzelBuyuler e;
    private final Set<UUID> kaziyor = new HashSet<>();

    KazmaBuyuleri(OzelBuyuler e) {
        this.e = e;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void kaz(BlockBreakEvent o) {
        Player p = o.getPlayer();
        if (kaziyor.contains(p.getUniqueId()) || p.isSneaking()) return;
        Block orta = o.getBlock();
        ItemStack kazma = p.getInventory().getItemInMainHand();
        if (e.seviye(Buyu.TUNEL, kazma, p) == 0 || !Tag.MINEABLE_PICKAXE.isTagged(orta.getType())) return;
        BlockFace yuz = p.getTargetBlockFace(7);
        if (yuz == null) return;
        float sertlik = orta.getType().getHardness();
        Material tur = kazma.getType();
        e.getServer().getScheduler().runTask(e, () -> tunel(p, orta, yuz, sertlik, tur));
    }

    private void tunel(Player p, Block orta, BlockFace yuz, float sertlik, Material tur) {
        if (!p.isOnline() || p.isDead()) return;
        kaziyor.add(p.getUniqueId());
        try {
            for (int a = -1; a <= 1; a++) for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                Block k = yuz.getModY() != 0 ? orta.getRelative(a, 0, b)
                        : yuz.getModX() != 0 ? orta.getRelative(0, a, b) : orta.getRelative(a, b, 0);
                ItemStack kazma = p.getInventory().getItemInMainHand();
                if (kazma.getType() != tur || kirilacak(p, kazma)) return;
                if (kazilir(k, kazma, sertlik)) p.breakBlock(k); // olay çalıştırır: koruma eklentileri engelleyebilir
            }
        } finally {
            kaziyor.remove(p.getUniqueId());
        }
    }

    private static boolean kazilir(Block b, ItemStack kazma, float sertlik) {
        Material m = b.getType();
        float s = m.getHardness();
        // Çok daha sert bloklar (obsidyen gibi) taş kazma hızıyla bedavaya kırılmasın
        return !m.isAir() && s >= 0 && s <= sertlik + 3
                && (Tag.MINEABLE_PICKAXE.isTagged(m) || Tag.MINEABLE_SHOVEL.isTagged(m))
                && b.isPreferredTool(kazma) && !(b.getState(false) instanceof TileState);
    }

    /** Aletin son canını tünel yemesin. */
    private static boolean kirilacak(Player p, ItemStack alet) {
        if (p.getGameMode() == GameMode.CREATIVE || !(alet.getItemMeta() instanceof Damageable d) || d.isUnbreakable()) return false;
        int enFazla = d.hasMaxDamage() ? d.getMaxDamage() : alet.getType().getMaxDurability();
        return enFazla > 0 && enFazla - d.getDamage() <= 1;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    void erit(BlockDropItemEvent o) {
        Player p = o.getPlayer();
        if (e.seviye(Buyu.FIRINCI, p.getInventory().getItemInMainHand(), p) == 0) return;
        ConfigurationSection liste = e.getConfig().getConfigurationSection("buyuler.firinci.eritilenler");
        if (liste == null) return;
        int eriyen = 0;
        for (Item i : o.getItems()) {
            ItemStack ham = i.getItemStack();
            String sonuc = liste.getString(ham.getType().name());
            Material m = sonuc == null ? null : Material.matchMaterial(sonuc);
            if (m == null || !m.isItem()) continue;
            i.setItemStack(ItemStack.of(m, ham.getAmount()));
            eriyen += ham.getAmount();
        }
        if (eriyen == 0) return;
        Location y = o.getBlock().getLocation().add(.5, .5, .5);
        y.getWorld().spawnParticle(Particle.FLAME, y, 12, .25, .25, .25, .02);
        y.getWorld().playSound(y, Sound.BLOCK_FIRE_EXTINGUISH, .25f, 1.8f);
        if (!e.getConfig().getBoolean("buyuler.firinci.xp", true)) return;
        double xp = eriyen * .7;
        int tam = (int) xp + (ThreadLocalRandom.current().nextDouble() < xp % 1 ? 1 : 0);
        if (tam > 0) y.getWorld().spawn(y, ExperienceOrb.class, k -> k.setExperience(tam));
    }
}
