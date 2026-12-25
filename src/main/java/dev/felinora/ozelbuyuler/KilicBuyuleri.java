package dev.felinora.ozelbuyuler;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

final class KilicBuyuleri implements Listener {
    private final OzelBuyuler e;
    private final Map<UUID, Integer> vuruslar = new HashMap<>();

    KilicBuyuleri(OzelBuyuler e) {
        this.e = e;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    void vurus(EntityDamageByEntityEvent o) {
        // Yalnızca doğrudan vuruş: süpürme ve yıldırımın kendi hasarı sayılmaz
        if (o.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;
        if (!(o.getDamager() instanceof Player p) || !(o.getEntity() instanceof LivingEntity hedef) || hedef instanceof ArmorStand) return;
        if (o.getFinalDamage() <= 0) return;
        ItemStack kilic = p.getInventory().getItemInMainHand();

        int emici = e.seviye(Buyu.CAN_EMICI, kilic, p);
        if (emici > 0) emici(p, hedef, Math.min(o.getFinalDamage(), hedef.getHealth()), emici);

        int yildirim = e.seviye(Buyu.YILDIRIM, kilic, p);
        if (yildirim > 0) yildirim(p, hedef, yildirim);
    }

    private void yildirim(Player p, LivingEntity hedef, int seviye) {
        int gereken = Math.max(1, (int) e.sayi(Buyu.YILDIRIM, "vurus"));
        int n = vuruslar.merge(p.getUniqueId(), 1, Integer::sum);
        p.sendActionBar(e.yazi("yildirim-sayac", "sayi", Math.min(n, gereken), "toplam", gereken));
        if (n < gereken) return;
        vuruslar.remove(p.getUniqueId());
        e.getServer().getScheduler().runTask(e, () -> {
            Location y = hedef.getLocation();
            y.getWorld().strikeLightningEffect(y); // yangın çıkarmaz, çevreye zarar vermez
            y.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, y.add(0, 1, 0), 40, .4, .8, .4, .3);
            if (hedef.isDead() || !p.isOnline()) return;
            hedef.setNoDamageTicks(0);
            hedef.damage(e.sayi(Buyu.YILDIRIM, "hasar") * seviye, DamageSource.builder(DamageType.LIGHTNING_BOLT)
                    .withCausingEntity(p).withDirectEntity(p).build());
        });
    }

    private void emici(Player p, LivingEntity hedef, double hasar, int seviye) {
        double can = Math.min(hasar * e.sayi(Buyu.CAN_EMICI, "yuzde") * seviye / 100, e.sayi(Buyu.CAN_EMICI, "en-fazla"));
        if (can <= 0 || p.isDead()) return;
        p.heal(can, EntityRegainHealthEvent.RegainReason.CUSTOM);
        Location bas = hedef.getLocation().add(0, hedef.getHeight() * .6, 0);
        var toz = new Particle.DustOptions(Color.fromRGB(230, 20, 50), 1.1f);
        new BukkitRunnable() {
            int t = 0;

            @Override
            public void run() {
                Location son = p.getLocation().add(0, 1, 0);
                if (++t > 8 || son.getWorld() != bas.getWorld()) {
                    cancel();
                    return;
                }
                Location nokta = bas.clone().add(son.toVector().subtract(bas.toVector()).multiply(t / 8.0));
                nokta.getWorld().spawnParticle(Particle.DUST, nokta, 4, .08, .08, .08, 0, toz);
            }
        }.runTaskTimer(e, 0, 1);
    }

    @EventHandler
    void cikis(PlayerQuitEvent o) {
        vuruslar.remove(o.getPlayer().getUniqueId());
    }
}
