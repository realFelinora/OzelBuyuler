# OzelBuyuler (Özel Büyüler)

Paper için **8 özel büyü**. Büyü masasından çıkar, örste birleşir, oyuncuların mod ya da doku paketi kurması gerekmez.

| Büyü | Eşya | Seviye | Ne yapar? |
|---|---|---|---|
| ⚡ Yıldırım | Kılıç | 3 | Her 5. vuruşta düşmana yıldırım düşer |
| ❤ Can Emici | Kılıç | 3 | Vurdukça can kazanırsın |
| ⛏ Tünel | Kazma | 1 | 3x3 kazar, eğilirsen tek blok kırar |
| 🔥 Fırıncı | Kazma | 1 | Demir, altın ve bakır erimiş düşer |
| 🌀 Işınlanma | Yay | 1 | Okun düştüğü yere ışınlanırsın |
| 💥 Patlayan Ok | Yay | 3 | Ok patlar, bloklara zarar vermez |
| 🌋 Lav Yürüyüşü | Bot | 2 | Lavın üstünde yürürsün, arkandan geri lava döner |
| 🐈‍⬛ 9 Can | Göğüslük | 1 | Ölecekken bir kez kurtarır (10 dk bekleme) |

9 Can masadan çıkmaz: Wither öldürünce %25 ihtimalle kitabı düşer.

## Kurulum
1. Jar'ı sunucunun `plugins` klasörüne at.
2. Sunucuyu yeniden başlat (`/reload` yetmez).

**Gereken:** Paper 1.21.11, Java 21+. Spigot'ta çalışmaz.

## Komutlar
| Komut | Açıklama | İzin |
|---|---|---|
| `/buyu` | Büyüleri gösteren menü | herkes |
| `/buyu ver <oyuncu> <büyü> [seviye]` | Büyü kitabı verir | `ozelbuyuler.yonetici` (OP) |
| `/buyu bas <büyü> [seviye]` | Elindeki eşyaya basar | `ozelbuyuler.yonetici` |
| `/buyu yenile` | Ayarları yeniler | `ozelbuyuler.yonetici` |

## Ayarlar
`plugins/OzelBuyuler/config.yml` içinden her büyüyü kapatabilir, hasarını, beklemesini, çıkma şansını ve köylülerin satıp satmayacağını değiştirebilirsin. İngilizce için `dil: en`.

Eklentiyi tamamen kaldırırsan eşyaların üstündeki özel büyüler de silinir. Sadece durdurmak istiyorsan `acik: false` yap.
