package dev.felinora.ozelbuyuler;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.tag.TagKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;

/** Eklentinin büyüleri. Anahtarları (ozelbuyuler:...) eşyalara kaydolur, değiştirme. */
public enum Buyu {
    YILDIRIM(ItemTypeTagKeys.SWORDS, 3, 0xFFE066, EquipmentSlotGroup.MAINHAND, Material.DIAMOND_SWORD),
    CAN_EMICI(ItemTypeTagKeys.SWORDS, 3, 0xFF5C7A, EquipmentSlotGroup.MAINHAND, Material.NETHERITE_SWORD),
    TUNEL(ItemTypeTagKeys.PICKAXES, 1, 0x7FD1FF, EquipmentSlotGroup.MAINHAND, Material.DIAMOND_PICKAXE),
    FIRINCI(ItemTypeTagKeys.PICKAXES, 1, 0xFF9A3C, EquipmentSlotGroup.MAINHAND, Material.GOLDEN_PICKAXE),
    ISINLANMA(ItemTypeTagKeys.ENCHANTABLE_BOW, 1, 0xC77DFF, EquipmentSlotGroup.HAND, Material.BOW),
    PATLAYAN_OK(ItemTypeTagKeys.ENCHANTABLE_BOW, 3, 0xFF6B35, EquipmentSlotGroup.HAND, Material.TNT),
    LAV_YURUYUSU(ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR, 2, 0xFF7F11, EquipmentSlotGroup.FEET, Material.LAVA_BUCKET),
    DOKUZ_CAN(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR, 1, 0xFFC93C, EquipmentSlotGroup.CHEST, Material.TOTEM_OF_UNDYING);

    final TagKey<ItemType> esyalar;
    final int enYuksek;
    final TextColor renk;
    final EquipmentSlotGroup yuva;
    final Material simge;
    final String ad = name().toLowerCase(java.util.Locale.ROOT);
    final TypedKey<Enchantment> anahtar = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("ozelbuyuler", ad));
    private Enchantment buyu;

    Buyu(TagKey<ItemType> esyalar, int enYuksek, int renk, EquipmentSlotGroup yuva, Material simge) {
        this.esyalar = esyalar;
        this.enYuksek = enYuksek;
        this.renk = TextColor.color(renk);
        this.yuva = yuva;
        this.simge = simge;
    }

    /** Sunucu açıldıktan sonra kullanılabilir. */
    Enchantment buyu() {
        if (buyu == null) {
            buyu = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).getOrThrow(anahtar);
        }
        return buyu;
    }

    int seviye(ItemStack esya) {
        return esya == null || esya.isEmpty() ? 0 : esya.getEnchantmentLevel(buyu());
    }

    static Buyu bul(String ad) {
        for (Buyu b : values()) if (b.ad.equalsIgnoreCase(ad)) return b;
        return null;
    }
}
