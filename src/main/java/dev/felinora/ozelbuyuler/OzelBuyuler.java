package dev.felinora.ozelbuyuler;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class OzelBuyuler extends JavaPlugin {
    private YamlConfiguration dil;
    private LavYuruyusu lav;
    private final Map<String, Long> beklemeler = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        yukle();
        lav = new LavYuruyusu(this);
        var p = getServer().getPluginManager();
        p.registerEvents(new KilicBuyuleri(this), this);
        p.registerEvents(new KazmaBuyuleri(this), this);
        p.registerEvents(new YayBuyuleri(this), this);
        p.registerEvents(lav, this);
        p.registerEvents(new DokuzCan(this), this);
        p.registerEvents(new Menu.Dinleyici(this), this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, olay ->
                olay.registrar().register("buyu", "Özel büyüler menüsü", List.of("ozelbuyu"), new Komut(this)));
    }

    @Override
    public void onDisable() {
        if (lav != null) lav.hepsiniGeriAl();
    }

    void yukle() {
        reloadConfig();
        dil = Onyukleyici.kaynak(getConfig().getString("dil", "tr").equalsIgnoreCase("en") ? "/dil-en.yml" : "/dil-tr.yml");
        beklemeler.clear();
    }

    boolean acik(Buyu b, World dunya) {
        return getConfig().getBoolean("buyuler." + b.ad + ".acik", true)
                && !getConfig().getStringList("haric-dunyalar").contains(dunya.getName());
    }

    /** Eşyadaki seviye; büyü kapalıysa ya da dünya hariçse 0. */
    int seviye(Buyu b, ItemStack esya, Entity sahip) {
        int s = b.seviye(esya);
        return s > 0 && acik(b, sahip.getWorld()) ? s : 0;
    }

    double sayi(Buyu b, String ayar) {
        return getConfig().getDouble("buyuler." + b.ad + "." + ayar);
    }

    /** Bekleme bittiyse 0 döner ve yenisini başlatır, bitmediyse kalan saniyeyi döner. */
    int bekle(UUID kim, Buyu b) {
        long simdi = System.currentTimeMillis();
        String k = kim + b.ad;
        long biter = beklemeler.getOrDefault(k, 0L);
        if (biter > simdi) return (int) Math.ceil((biter - simdi) / 1000.0);
        beklemeler.put(k, simdi + (long) (sayi(b, "bekleme") * 1000));
        return 0;
    }

    String ham(String yol) {
        return dil.getString(yol, yol);
    }

    Component yazi(String yol, Object... degerler) {
        String s = ham(yol);
        for (int i = 0; i + 1 < degerler.length; i += 2) s = s.replace("%" + degerler[i] + "%", String.valueOf(degerler[i + 1]));
        return MiniMessage.miniMessage().deserialize(s);
    }

    Component mesaj(String yol, Object... degerler) {
        return yazi("onek").append(yazi(yol, degerler));
    }

    String ad(Buyu b) {
        return ham("buyu." + b.ad + ".ad");
    }

    static ItemStack kitap(Buyu b, int seviye) {
        ItemStack k = ItemStack.of(Material.ENCHANTED_BOOK);
        Enchantment e = b.buyu();
        k.editMeta(EnchantmentStorageMeta.class, m -> m.addStoredEnchant(e, Math.clamp(seviye, 1, b.enYuksek), false));
        return k;
    }
}
