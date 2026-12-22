[English](README.md) · [Türkçe](README.tr.md) · [Deutsch](README.de.md) · [العربية](README.ar.md) · [Kurmancî](README.ku.md) · [Español](README.es.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md)

# NextLog

[İş akışı ve algoritma](docs/WORKFLOW.tr.md)

**NextLife modülü.**

![NextLog: İşlem ve sistem olaylarını kaydeder](assets/module-cover.webp)

## NextLife’taki görevi

İzin verilen işlem ve güvenlik olaylarını kaydeder. Kayıt, tek başına insan faydasının kanıtı değildir.

### Kapsam ve güvenceler

Yalnızca gerekli olay verileri kaydedilir ve kayıtlara erişim sınırlandırılır. Kayıt, insanların fayda gördüğünü tek başına göstermez.

## İlgili modüller

- [NextRole](https://github.com/human-centered-computing/nextrole/blob/main/README.tr.md) · Kimin, hangi işlemi, hangi yetki sınırları içinde yapabileceğini tanımlar.
- [NextAI](https://github.com/human-centered-computing/nextai/blob/main/README.tr.md) · Ortak model ve araç altyapısıdır. İşlem öncesinde yetkiyi ve gereken onayı denetler.
- [NextAudit](https://github.com/human-centered-computing/nextaudit/blob/main/README.tr.md) · Kanıtı ve ilgili sürümü bağımsız olarak doğrular; onay kararı vermez.

## Mevcut dokümantasyon

> Uygulama kodu ve yerel Compose projesi şu anda Framework içinde kalmaktadır; bağımsız kod aktarımı ve doğrulaması ayrı çalışmadır. Bu depo çalışan bir kurulum iddiasında bulunmaz.
>
> [Kaynak tanım](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextLog/README.tr.md) · [Planlama ve analiz](https://github.com/human-centered-computing/nextroadmap/tree/main/NextLog)

> **Yerelleştirme standardı:** İngilizce esas, varsayılan ve yedek dildir; Almanca, Türkçe ve Arapça zorunlu seçilebilir çevirilerdir. Mevcut ek diller korunabilir. Bkz. [HCC politikası](https://github.com/human-centered-computing/.github/blob/main/POLICIES.md#10-multilingual-and-universal-design).

## NextLife içindeki konumu

![NextLog: İşlem ve sistem olaylarını kaydeder. Kayıtlara sınırlı erişim.](assets/module-relationships.tr.svg)

## Depo ve modül bağımlılıkları

- **Bağımsız ürün deposu:** [NextLog](https://github.com/human-centered-computing/nextlog)
- [Framework depo kataloğu](https://github.com/human-centered-computing/nextlife-framework/blob/main/README.tr.md)

**İlgili modüller ve depolar (tasarım bağlantılarıdır; çalışan entegrasyon kanıtı değildir):**

- [NextID](https://github.com/human-centered-computing/nextid) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextID/README.tr.md)
- [NextRole](https://github.com/human-centered-computing/nextrole) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextRole/README.tr.md)
- [NextMonitor](https://github.com/human-centered-computing/nextmonitor) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextMonitor/README.tr.md)
- [NextAudit](https://github.com/human-centered-computing/nextaudit) · [Framework tanımı](https://github.com/human-centered-computing/nextlife-framework/blob/main/NextAudit/README.tr.md)

## Amaç

NextLog, NextLife platformunda uygulama günlükleri, operasyonel izleme, hata inceleme ve güvenlik olaylarının toplanması için planlanan uygulama çalışma alanıdır.

## Tasarım ve kabul ölçütleri (önerilen)

Yapılandırılmış olayları, hassas verilerin maskelenmesini, saklama koşullarını ve asgari yetkiyle erişimi tanımlayın. Operasyonel günlükleri bağımsız denetim kanıtlarından ayırın.

## Mimari

Uygulamaya özgü ayarlar, arayüzler ve entegrasyonlar burada bulunur. Ortak açık kaynak Core bileşenlerini buraya kopyalamak yerine [merkezî Core kataloğundan](https://github.com/human-centered-computing/nextlife-framework/blob/main/Core/README.tr.md) sürümleri belirlenerek kullanırız.

## Mevcut çalışma ve yerel uygulama

[Kişisel NextLife uygulama klasörü](https://github.com/muratdelen/NextLife/tree/main/apps/NextLog) tarihsel referans olarak korunur. Sonraki taşımalardan önce bağımlılıklar, lisanslar, gizlilik ve sır niteliğindeki veriler gözden geçirilmelidir.

Bu çalışma alanı artık bağımsız bir Compose projesi içerir. Arayüz `../NextLife/frontend` üzerinden, özel NextConfig tarafından sağlanan modüle özgü çalışma zamanı ayarlarıyla derlenir. Her kurulum kendi ağına ve yaşam döngüsüne sahiptir. NextID'ye modüller arası Compose bağımlılığı yerine URL üzerinden erişilir.

NextLog, kullanıcıya ait özel günlük ürününü `backend/` altında derler; kaynak sahipliği ve köken bilgisi korunarak f8b19a813c419a636af01ccd95b5c187473301f2 revizyonundan taşınmıştır. Üçüncü taraf açık kaynak Core değildir.

Harran ayarları yalnızca [NextConfig](https://github.com/human-centered-computing/nextconfig/tree/main/harran.edu.tr) içinde tutulur. `scripts/module.sh` başlatıcısını kullanın. Bkz. [taşıma kaynak bilgisi](https://github.com/human-centered-computing/nextlife-framework/blob/main/migration-provenance.json). 30 Kasım 2026 yerel SSO/API kontrollerinin başarılı olduğu raporlandı; canlı sisteme geçiş iddiası yoktur. Uygulama kodu ve yerel Compose projesi şu anda Framework içinde kalmaktadır; bağımsız kod aktarımı ve doğrulaması ayrı çalışmadır. Bu depo çalışan bir kurulum iddiasında bulunmaz.

## Kaynak ve Docker komutları

Ürün kaynağı bu bağımsız depodadır. Framework tanım ve mimari başvurusudur. Harran ayarları NextConfig altından alınır.

```bash
docker build -t hcc/nextlog:local .
cd ../nextconfig/harran.edu.tr/NextLog
./run.sh up -d --build
# Hazırlık sonrası eşdeğer Docker komutu:
docker compose --env-file .runtime/deployment.env -f docker-compose.yml up -d --build
```

Parolalar ve TLS anahtarları Git'e veya imaja yazılmaz. Her modül ayrı proje/veritabanı yaşam döngüsüne sahiptir; ortak giriş NextID üzerinden yapılır.

## Alan adıyla yerel çalıştırma

```bash
cd ../nextconfig/harran.edu.tr/NextLog
./run.sh up -d --build
```

Tüm kaynaklar sabitlenmiş HCC depo sürümlerinden alınır; eski NETXLIFE klasörü çalışma bağımlılığı değildir. Yerel alan adı ve sertifika kurulumundaki yönetici adımı NextConfig içinde açıklanır. Yeni adresler https://nextlife.harran.edu.tr ve https://nextid.harran.edu.tr olacaktır.

- [Kişisel verisiz modül teşhis kayıtları ve hata kodları](docs/MODULE-DIAGNOSTICS.tr.md)
