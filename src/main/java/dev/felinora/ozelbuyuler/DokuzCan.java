package dev.felinora.ozelbuyuler;

import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.persistence.PersistentDataType;

import java.util.concurrent.ThreadLocalRandom;

final class DokuzCan implements Listener {
    private final OzelBuyuler e;
    private final NamespacedKey hazir;

    DokuzCan(OzelBuyuler e) {
        this.e = e;
        hazir = new NamespacedKey(e, "dokuz_can_hazir");
    }

    /** Oyun ölüm anında bu olayı totem yokken "iptal" olarak çağırır; iptali kaldırınca oyuncu ölmez. */
    @EventHandler(priority = EventPriority.HIGH)
    void olum(EntityResurrectEvent o) {
        if (!o.isCancelled() || !(o.getEntity() instanceof Player p)) return; // elinde totem varsa önce o çalışsın
        if (e.seviye(Buyu.DOKUZ_CAN, p.getInventory().getChestplate(), p) == 0) return;
        long simdi = System.currentTimeMillis();
        if (p.getPersistentDataContainer().getOrDefault(hazir, PersistentDataType.LONG, 0L) > simdi) return;
        long bekleme = Math.max(0, (long) e.sayi(Buyu.DOKUZ_CAN, "bekleme"));
        p.getPersistentDataContainer().set(hazir, PersistentDataType.LONG, simdi + bekleme * 1000);
        o.setCancelled(false);
        e.getServer().getScheduler().runTask(e, () -> kurtar(p));
        if (bekleme > 0) e.getServer().getScheduler().runTaskLater(e, () -> {
            if (p.isOnline()) p.sendMessage(e.mesaj("dokuz-can-hazir"));
        }, bekleme * 20);
    }

    private void kurtar(Player p) {
        if (!p.isOnline() || p.isDead()) return;
        double enFazla = p.getAttribute(Attribute.MAX_HEALTH).getValue();
        p.setHealth(Math.clamp(e.sayi(Buyu.DOKUZ_CAN, "can"), Math.min(p.getHealth(), enFazla), enFazla));
        p.setFireTicks(0);
        p.setFallDistance(0);
        Location y = p.getLocation().add(0, 1, 0);
        y.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, y, 120, .4, .8, .4, .5);
        y.getWorld().spawnParticle(Particle.LARGE_SMOKE, y, 40, .5, .8, .5, .03);
        y.getWorld().playSound(y, Sound.ITEM_TOTEM_USE, .7f, 1.3f);
        y.getWorld().playSound(y, Sound.ENTITY_CAT_AMBIENT, 1.5f, .7f);
        p.showTitle(Title.title(e.yazi("dokuz-can"), e.yazi("dokuz-can-alt")));
    }

    @EventHandler
    void dusme(EntityDeathEvent o) {
        double sans = e.getConfig().getDouble("buyuler.dokuz_can.dusme." + o.getEntityType().name(), 0);
        if (sans > 0 && e.acik(Buyu.DOKUZ_CAN, o.getEntity().getWorld()) && ThreadLocalRandom.current().nextDouble(100) < sans)
            o.getDrops().add(OzelBuyuler.kitap(Buyu.DOKUZ_CAN, 1));
    }
}
