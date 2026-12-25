package dev.felinora.ozelbuyuler;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

@SuppressWarnings("UnstableApiUsage")
final class Komut implements BasicCommand {
    private final OzelBuyuler e;

    Komut(OzelBuyuler e) {
        this.e = e;
    }

    @Override
    public void execute(CommandSourceStack kaynak, String[] a) {
        CommandSender k = kaynak.getSender();
        if (a.length == 0) {
            if (k instanceof Player p) p.openInventory(new Menu(e, p).getInventory());
            else k.sendMessage(e.mesaj("kullanim"));
            return;
        }
        if (!k.hasPermission("ozelbuyuler.yonetici")) {
            k.sendMessage(e.mesaj("yetki-yok"));
            return;
        }
        switch (a[0].toLowerCase(java.util.Locale.ROOT)) {
            case "yenile" -> {
                e.yukle();
                k.sendMessage(e.mesaj("yenilendi"));
            }
            case "ver" -> {
                if (a.length < 3) {
                    k.sendMessage(e.mesaj("kullanim"));
                    return;
                }
                Player hedef = e.getServer().getPlayerExact(a[1]);
                Buyu b = Buyu.bul(a[2]);
                if (hedef == null || b == null) {
                    k.sendMessage(e.mesaj(hedef == null ? "oyuncu-yok" : "buyu-yok"));
                    return;
                }
                int s = seviye(a, 3, b);
                ver(hedef, OzelBuyuler.kitap(b, s));
                k.sendMessage(e.mesaj("verildi", "oyuncu", hedef.getName(), "buyu", e.ad(b), "seviye", s));
            }
            case "bas" -> {
                Buyu b = a.length < 2 ? null : Buyu.bul(a[1]);
                if (!(k instanceof Player p) || b == null) {
                    k.sendMessage(e.mesaj(a.length < 2 ? "kullanim" : "buyu-yok"));
                    return;
                }
                ItemStack el = p.getInventory().getItemInMainHand();
                if (el.isEmpty() || !b.buyu().canEnchantItem(el)) {
                    k.sendMessage(e.mesaj("uymaz"));
                    return;
                }
                int s = seviye(a, 2, b);
                el.addEnchantment(b.buyu(), s);
                k.sendMessage(e.mesaj("basildi", "buyu", e.ad(b), "seviye", s));
            }
            default -> k.sendMessage(e.mesaj("kullanim"));
        }
    }

    static void ver(Player p, ItemStack esya) {
        p.getInventory().addItem(esya).values().forEach(k -> p.getWorld().dropItem(p.getLocation(), k));
    }

    private static int seviye(String[] a, int sira, Buyu b) {
        try {
            return a.length > sira ? Math.clamp(Integer.parseInt(a[sira]), 1, b.enYuksek) : b.enYuksek;
        } catch (NumberFormatException x) {
            return b.enYuksek;
        }
    }

    @Override
    public Collection<String> suggest(CommandSourceStack kaynak, String[] a) {
        if (!kaynak.getSender().hasPermission("ozelbuyuler.yonetici")) return List.of();
        String son = a.length == 0 ? "" : a[a.length - 1].toLowerCase(java.util.Locale.ROOT);
        boolean ver = a.length > 0 && a[0].equalsIgnoreCase("ver"), bas = a.length > 0 && a[0].equalsIgnoreCase("bas");
        Stream<String> s = a.length <= 1 ? Stream.of("ver", "bas", "yenile")
                : ver && a.length == 2 ? e.getServer().getOnlinePlayers().stream().map(Player::getName)
                : ver && a.length == 3 || bas && a.length == 2 ? Arrays.stream(Buyu.values()).map(b -> b.ad) : Stream.empty();
        return s.filter(x -> x.toLowerCase(java.util.Locale.ROOT).startsWith(son)).toList();
    }
}
