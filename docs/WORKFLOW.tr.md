# NextLog · Yetkili olaydan işletim kanıtına

[English](WORKFLOW.md) · [Türkçe](WORKFLOW.tr.md) · [Modül sayfası](../README.tr.md)

**Yerel ürün kaynağı; yeni dağıtım denetlenmedi.** Bu dokümantasyon değişikliği yeni bir çalışma zamanı testi veya dağıtım kanıtı değildir.

![İş akışı ve durma koşulu](../assets/workflow.tr.svg)

## Algoritma

1. **Doğru olay türünü seç.** İşletim günlükleri için `/api/application-logs`, denetim olayları için `/api/audit-events`, olay müdahalesi için `/api/developer-incidents` kullan. Birini diğerinin kanıtı sayma.
2. **Yalnız gerekli yetkili veriyi gönder.** Erişim kuralına göre ilgili kaynak, olay zamanı, ilişkilendirme ve kapsamı kaydet. Sırları, özel içeriği ve ilgisiz kişisel veriyi ekleme.
3. **İzin kapsamında sorgula.** İzinli modül ve zaman filtrelerini uygula; gözlenen alt kümeyi bildir. Eksik kayıt veya zaman aralığından olay uydurma.
4. **Olay müdahalesini ayır.** Yetkili kişi olay kaydını okuma, işlem, çözme veya yeniden açma akışıyla yönetir. Gösterge sayısı işlem kanıtı değildir.
5. **İzlenebilir kanıt sun.** Kaynak sürümünü ve açık boşluğu yaz. Ham günlükler korumalı kalsın; işletim kanıtı NextAudit doğrulaması, onay veya insan faydası yerine geçmez.

## Durma koşulu

**Kayıt erişilemez veya yetkisiz.** Eksik de; olay uydurma.

## Önerilen kabul kontrolleri

- Kurgusal olay ile işletim günlüğü ayrı ayırt edilebilsin.
- Erişilemeyen olay kaydı olay yok değil, bilinmiyor olarak görülsün.
- Açık destek kanıtında ham kısıtlı veri bulunmasın.

## Kaynak ve kapsam

- İncelenen `main` commit’i: `7787a61be1d80ce8c839a61727ebdebbfd59c590`.
- [Ürün README’si](../README.md)
- [NextLog analizi](https://github.com/human-centered-computing/nextroadmap/blob/main/NextLog/ANALYSIS.md)
