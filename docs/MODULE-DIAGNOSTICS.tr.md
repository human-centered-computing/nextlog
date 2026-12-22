# Kişisel verisiz modül teşhis kayıtları

Modülün çalışması veya bağımlılığı bozulduğunda NextLog **Uygulama kayıtları** ekranında kaynak modül, olay zamanı, seviye, işlem ve sabit hata kodu görünür. Bağımlılık ve uygulamanın döndürdüğü HTTP durumu ayrıntıya eklenir. Olayı, ekranda görünen metin yerine benzersiz teknik kodla tanımla; aynı sorun birden çok ekranda görülürse kaydı kaynak serviste üret. Geçersiz form alanı, sonuç bulunmaması ve normal iş akışı uyarıları teknik hata olarak kaydedilmez.

## Gizlilik ve bağımsız çalışma

Teşhis uç noktası yalnız önceden tanımlı olay kodunu kabul eder. Kaynak modül ve karşılık gelen güvenli açıklama NextLog tarafından belirlenir. Ad, e-posta, kullanıcı/kurum kimliği, IP, oturum veya istek kimliği, yetki başlığı, çerez, dosya/form içeriği, sorgu dizgesi, ham servis yanıtı, hatanın ham metni ve stack trace bu akışta alınmaz. Mevcut denetim ve oturum kayıtları farklı bir işleve sahiptir; bu standart onları kapsamaz veya değiştirmez. Olay okuma NextLog erişim yetkisine bağlıdır.

Her üretici kendi teşhis yetkisine sahip olmalıdır; eski geniş kapsamlı kayıt anahtarı paylaşılmaz. Yerel başlangıç, NextVoice için tek bir kısıtlı anahtarı kurulum dizininde 0600 izinle oluşturur. Anahtar imaja, tarayıcıya veya kaynak koduna konmaz. Normal işlemler NextLog’a bağlı değildir: gönderim asenkrondur, arızada güvenli teknik kod modülün yerel kaydında kalır. NextVoice aynı kodu süreç başına en çok dakikada bir gönderir; bu sınırlama kapsamlı teslim veya kalıcılık garantisi değildir.

## İlk uygulama: NextVoice → NextOrg

| Olay kodu | Seviye | Anlam |
| --- | --- | --- |
| `DIRECTORY_NOT_CONFIGURED` | WARN | Bağlantı yapılandırması eksik |
| `DIRECTORY_AUTH_FAILED` | ERROR | Servis kimliği veya okuma yetkisi başarısız |
| `DIRECTORY_UNAVAILABLE` | ERROR | Bağımlılık erişilemedi veya başarılı cevap vermedi |
| `DIRECTORY_INVALID_RESPONSE` | ERROR | Yanıt beklenen şemaya veya kapsama uymadı |
| `DIRECTORY_TIMEOUT` | ERROR | İstek zamanında tamamlanmadı |

## Kapatma değerlendirmesi: NextVoice → NextID

| Olay kodu | Seviye | Anlam |
| --- | --- | --- |
| `OWNER_SESSION_UNAVAILABLE` | ERROR | Değerlendirme sırasında oturum doğrulaması geçici olarak kullanılamıyor |
| `OWNER_DIRECTORY_UNAVAILABLE` | ERROR | Değerlendirme sırasında hesap dizini geçici olarak kullanılamıyor |

Başka bir modül eklerken kendi servis yetkisi, dar olay listesi ve kişisel veri reddi için otomatik test ekle. Bir modülde bu bağlantının varlığını kod ve gerçek kayıtla ayrı ayrı doğrula.

## İsteğe bağlı GitHub bildirimi

Yetkili kullanıcı, teknik ayrıntıdaki izin listeli özeti önizler ve isterse kopyalar. GitHub bağlantısı yalnız ilgili deponun Issues ekranını açar; URL’ye kayıt veya veri eklenmez ve otomatik paylaşım yapılmaz. Kullanıcı önizleyip kendisi gönderir. NextVoice bağlantı hatasının adresi [NextVoice Issues](https://github.com/human-centered-computing/nextvoice/issues); dağıtım ve paketleme hataları ise NextSetup’a aittir.

NextLog tam kayıt zamanını ve varsa imaj derleme metadata’sından gelen modül sürümünü gösterir. Paylaşım önizlemesinde kesin saat ve kayıt numarası yerine yalnız UTC tarihi bulunur. Sürüm bilgisi yoksa çıkarsanmaz. GitHub issue’daki sürüm, düzeltme sonrası aynı olayın hangi yeni sürümde tekrar test edileceğini belirlemek içindir.

NextVoice olay kataloğunun sahibi **NextShield**’dır. NextLog, `nextshield/policies/diagnostics-v1.json` dosyasının sürümü sabitlenmiş, byte düzeyinde aynı kopyasını kullanır; güncelleme sırasında kaynak ve paket arasındaki eşitlik kontrol edilir. Bu akışta NextShield’a ham metin gönderilmez ve ek bir ağ bağımlılığı oluşmaz. NextShield’ın yetkili iç maskeleme işlemi ayrı bir kullanım içindir; maskeleme sonucu anonimlik garantisi vermez ve GitHub’a ham metin taşıma yolu değildir.
