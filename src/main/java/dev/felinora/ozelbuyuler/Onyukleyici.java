package dev.felinora.ozelbuyuler;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry.EnchantmentCost;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.EnchantmentKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.set.RegistrySet;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Büyüleri sunucu açılırken oyunun kendi büyü listesine ekler: masa, örs ve kitaplar kendiliğinden çalışır. */
@SuppressWarnings("UnstableApiUsage")
public final class Onyukleyici implements PluginBootstrap {
    @Override
    public void bootstrap(BootstrapContext ctx) {
        YamlConfiguration ayar = ayarOku(ctx);
        YamlConfiguration dil = kaynak(ayar.getString("dil", "tr").equalsIgnoreCase("en") ? "/dil-en.yml" : "/dil-tr.yml");

        ctx.getLifecycleManager().registerEventHandler(RegistryEvents.ENCHANTMENT.compose().newHandler(olay -> {
            for (Buyu b : Buyu.values()) {
                int agirlik = Math.clamp(ayar.getInt("buyuler." + b.ad + ".agirlik", 2), 1, 1024);
                olay.registry().register(b.anahtar, k -> k
                        .description(Component.text(dil.getString("buyu." + b.ad + ".ad", b.ad), b.renk))
                        .supportedItems(olay.getOrCreateTag(b.esyalar))
                        .weight(agirlik)
                        .maxLevel(b.enYuksek)
                        .minimumCost(EnchantmentCost.of(b.enYuksek == 1 ? 15 : 10, 8))
                        .maximumCost(EnchantmentCost.of(b.enYuksek == 1 ? 65 : 40, 8))
                        .anvilCost(4)
                        .activeSlots(b.yuva)
                        .exclusiveWith(RegistrySet.keySet(RegistryKey.ENCHANTMENT, cakisan(b))));
            }
        }));

        ctx.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), olay -> {
            List<TypedKey<Enchantment>> masa = new ArrayList<>(), koylu = new ArrayList<>();
            for (Buyu b : Buyu.values()) {
                String yol = "buyuler." + b.ad + ".";
                if (!ayar.getBoolean(yol + "acik", true)) continue;
                if (ayar.getBoolean(yol + "masa", b != Buyu.DOKUZ_CAN)) masa.add(b.anahtar);
                if (ayar.getBoolean(yol + "koylu", b != Buyu.DOKUZ_CAN)) koylu.add(b.anahtar);
            }
            if (!masa.isEmpty()) olay.registrar().addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE, masa);
            if (!koylu.isEmpty()) olay.registrar().addToTag(EnchantmentTagKeys.TRADEABLE, koylu);
        });
    }

    private static List<TypedKey<Enchantment>> cakisan(Buyu b) {
        return switch (b) {
            case FIRINCI -> List.of(EnchantmentKeys.SILK_TOUCH);
            case LAV_YURUYUSU -> List.of(EnchantmentKeys.FROST_WALKER);
            case PATLAYAN_OK -> List.of(Buyu.ISINLANMA.anahtar);
            default -> List.of();
        };
    }

    private static YamlConfiguration ayarOku(BootstrapContext ctx) {
        Path dosya = ctx.getDataDirectory().resolve("config.yml");
        if (Files.exists(dosya)) {
            YamlConfiguration y = new YamlConfiguration();
            try {
                y.load(dosya.toFile());
                return y;
            } catch (Exception e) {
                ctx.getLogger().error("config.yml okunamadı, varsayılan ayarlar kullanılıyor: {}", e.getMessage());
            }
        }
        return kaynak("/config.yml");
    }

    static YamlConfiguration kaynak(String ad) {
        try (InputStream g = Onyukleyici.class.getResourceAsStream(ad)) {
            return YamlConfiguration.loadConfiguration(new InputStreamReader(g, StandardCharsets.UTF_8));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
