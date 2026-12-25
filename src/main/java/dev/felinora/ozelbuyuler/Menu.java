package dev.felinora.ozelbuyuler;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

final class Menu implements InventoryHolder {
    private static final int[] YERLER = {10, 12, 14, 16, 19, 21, 23, 25};
    private final Inventory env;

    Menu(OzelBuyuler e, Player p) {
        env = e.getServer().createInventory(this, 36, e.yazi("menu.baslik"));
        ItemStack bos = ItemStack.of(Material.BLACK_STAINED_GLASS_PANE);
        bos.editMeta(m -> m.setHideTooltip(true));
        for (int i = 0; i < env.getSize(); i++) env.setItem(i, bos);
        for (Buyu b : Buyu.values()) env.setItem(YERLER[b.ordinal()], simge(e, b, p));
    }

    private static ItemStack simge(OzelBuyuler e, Buyu b, Player p) {
        String yol = "buyuler." + b.ad + ".";
        List<Component> satir = new ArrayList<>();
        satir.add(Component.text(e.ham("buyu." + b.ad + ".aciklama").replace("%vurus%", String.valueOf((int) e.sayi(Buyu.YILDIRIM, "vurus"))), NamedTextColor.WHITE));
        satir.add(Component.empty());
        satir.add(e.yazi("menu.esya", "esya", e.ham("buyu." + b.ad + ".esya")));
        satir.add(e.yazi("menu.seviye", "seviye", b.enYuksek));
        satir.add(e.yazi(!e.getConfig().getBoolean(yol + "acik", true) ? "menu.kapali"
                : e.getConfig().getBoolean(yol + "masa", b != Buyu.DOKUZ_CAN) ? "menu.masa" : "menu.nadir"));
        if (p.hasPermission("ozelbuyuler.yonetici")) satir.add(e.yazi("menu.al"));
        ItemStack s = ItemStack.of(b.simge);
        s.editMeta(m -> {
            m.displayName(Component.text(e.ad(b), b.renk, TextDecoration.BOLD).decoration(TextDecoration.ITALIC, false));
            m.lore(satir.stream().map(c -> c.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)).toList());
            m.setEnchantmentGlintOverride(true);
            m.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        });
        return s;
    }

    @Override
    public Inventory getInventory() {
        return env;
    }

    record Dinleyici(OzelBuyuler e) implements Listener {
        @EventHandler
        void tikla(InventoryClickEvent o) {
            if (!(o.getInventory().getHolder(false) instanceof Menu)) return;
            o.setCancelled(true);
            if (!(o.getWhoClicked() instanceof Player p) || !p.hasPermission("ozelbuyuler.yonetici")) return;
            for (Buyu b : Buyu.values()) if (o.getRawSlot() == YERLER[b.ordinal()]) {
                Komut.ver(p, OzelBuyuler.kitap(b, b.enYuksek));
                p.playSound(p, Sound.BLOCK_ENCHANTMENT_TABLE_USE, .7f, 1.3f);
            }
        }

        @EventHandler
        void surukle(InventoryDragEvent o) {
            if (o.getInventory().getHolder(false) instanceof Menu) o.setCancelled(true);
        }
    }
}
