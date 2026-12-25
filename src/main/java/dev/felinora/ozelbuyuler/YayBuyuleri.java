package dev.felinora.ozelbuyuler;

import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

final class YayBuyuleri implements Listener {
    private final OzelBuyuler e;
    private final NamespacedKey isinla, patla;

    YayBuyuleri(OzelBuyuler e) {
        this.e = e;
        isinla = new NamespacedKey(e, "isinla");
        patla = new NamespacedKey(e, "patla");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void at(EntityShootBowEvent o) {
        if (!(o.getEntity() instanceof Player p) || !(o.getProjectile() instanceof AbstractArrow ok)) return;
        if (e.seviye(Buyu.ISINLANMA, o.getBow(), p) > 0) isaretle(p, ok, Buyu.ISINLANMA, isinla, 1, Particle.PORTAL);
        int s = e.seviye(Buyu.PATLAYAN_OK, o.getBow(), p);
        if (s > 0) isaretle(p, ok, Buyu.PATLAYAN_OK, patla, s, Particle.FLAME);
    }

    private void isaretle(Player p, AbstractArrow ok, Buyu b, NamespacedKey k, int seviye, Particle iz) {
        int kalan = e.bekle(p.getUniqueId(), b);
        if (kalan > 0) {
            p.sendActionBar(e.yazi("bekleme", "buyu", e.ad(b), "saniye", kalan));
            return; // normal ok olarak uçar
        }
        ok.getPersistentDataContainer().set(k, PersistentDataType.INTEGER, seviye);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                if (++t > 200 || !ok.isValid() || ok.isInBlock()) {
                    cancel();
                    return;
                }
                ok.getWorld().spawnParticle(iz, ok.getLocation(), 4, .05, .05, .05, .01);
            }
        }.runTaskTimer(e, 1, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void isabet(ProjectileHitEvent o) {
        if (!(o.getEntity() instanceof AbstractArrow ok) || !(ok.getShooter() instanceof Player p)) return;
        var veri = ok.getPersistentDataContainer();
        if (veri.has(isinla)) {
            veri.remove(isinla);
            Location hedef = o.getHitBlock() != null && o.getHitBlockFace() != null
                    ? o.getHitBlock().getRelative(o.getHitBlockFace()).getLocation().add(.5, 0, .5)
                    : o.getHitEntity() != null ? o.getHitEntity().getLocation() : ok.getLocation();
            e.getServer().getScheduler().runTask(e, () -> isinla(p, hedef, ok));
        }
        Integer guc = veri.get(patla, PersistentDataType.INTEGER);
        if (guc != null) {
            veri.remove(patla);
            Location yer = o.getHitEntity() != null ? o.getHitEntity().getLocation().add(0, .5, 0)
                    : ok.getLocation().subtract(ok.getVelocity().normalize().multiply(.3));
            LivingEntity vurulan = o.getHitEntity() instanceof LivingEntity l ? l : null;
            e.getServer().getScheduler().runTask(e, () -> patla(p, yer, guc, vurulan, ok));
        }
    }

    private void isinla(Player p, Location hedef, AbstractArrow ok) {
        if (!p.isOnline() || p.isDead() || p.getWorld() != hedef.getWorld() || !hedef.getWorld().getWorldBorder().isInside(hedef)) return;
        Location yer = null;
        for (int dy : new int[]{0, -1, 1, 2}) { // tavana ya da alçak yere gelirse sığdığı yeri bul
            Block b = hedef.getBlock().getRelative(0, dy, 0);
            if (b.isPassable() && b.getRelative(0, 1, 0).isPassable()) {
                yer = hedef.clone().add(0, dy, 0);
                break;
            }
        }
        if (yer == null) return;
        yer.setYaw(p.getYaw());
        yer.setPitch(p.getPitch());
        Location eski = p.getLocation();
        if (p.isInsideVehicle()) p.leaveVehicle();
        // Ender incisi sebebi: bölge korumaları inciyi engelliyorsa bunu da engeller
        if (!p.teleport(yer, PlayerTeleportEvent.TeleportCause.ENDER_PEARL)) return;
        p.setFallDistance(0);
        ok.remove();
        for (Location l : new Location[]{eski, yer}) {
            l.getWorld().spawnParticle(Particle.REVERSE_PORTAL, l.clone().add(0, 1, 0), 60, .3, .6, .3, .08);
            l.getWorld().playSound(l, Sound.ENTITY_ENDERMAN_TELEPORT, 1, 1.1f);
        }
        double hasar = e.sayi(Buyu.ISINLANMA, "hasar");
        if (hasar > 0) p.damage(hasar, DamageSource.builder(DamageType.ENDER_PEARL).build());
    }

    private void patla(Player p, Location yer, int seviye, LivingEntity vurulan, AbstractArrow ok) {
        World d = yer.getWorld();
        d.spawnParticle(Particle.EXPLOSION_EMITTER, yer, 1);
        d.spawnParticle(Particle.FLAME, yer, 40, .5, .5, .5, .12);
        d.playSound(yer, Sound.ENTITY_GENERIC_EXPLODE, 2, 1.1f);
        double yaricap = Math.max(.5, e.sayi(Buyu.PATLAYAN_OK, "yaricap")), hasar = e.sayi(Buyu.PATLAYAN_OK, "hasar") * seviye;
        for (LivingEntity c : yer.getNearbyLivingEntities(yaricap)) {
            if (c.equals(p) || c instanceof ArmorStand || c instanceof Tameable t && p.getUniqueId().equals(t.getOwnerUniqueId())) continue;
            Vector yon = c.getLocation().add(0, c.getHeight() / 2, 0).toVector().subtract(yer.toVector());
            double uzak = yon.length();
            if (uzak > yaricap + 1 || c != vurulan && uzak > .1
                    && d.rayTraceBlocks(yer, yon, uzak, FluidCollisionMode.NEVER, true) != null) continue; // duvar arkası
            double once = c.getHealth() + c.getAbsorptionAmount();
            c.setNoDamageTicks(0);
            c.damage(hasar * (1 - .6 * Math.min(1, uzak / yaricap)), DamageSource.builder(DamageType.PLAYER_EXPLOSION)
                    .withCausingEntity(p).withDirectEntity(p).build());
            // Hasar engellendiyse (koruma, PvP kapalı) savurma da yok
            if (c.getHealth() + c.getAbsorptionAmount() < once && uzak > .01)
                c.setVelocity(c.getVelocity().add(yon.normalize().multiply(.5).setY(.35)));
        }
        ok.remove();
    }
}
