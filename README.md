# Görev Takip Uygulaması

Kendi belirlediğiniz sürelerde odaklanarak görev tamamlamaya dayalı masaüstü bir görev takip uygulamasıdır. Tamamlanan görevlerden **XP**, **odak kristali** ve **günlük seri** kazanılır; biriken kristaller mağazada harcanabilir. Java Swing ve MySQL kullanılarak geliştirilmiştir.

## Özellikler

- **Görev Yönetimi ve Sayaç:** Dakika ve saniye girilerek yeni görev eklenir; görev adı yazıldıktan sonra `Enter` tuşuna basıldığında da hızlı ekleme yapılır. Boş görev adı veya sıfır süre girildiğinde uyarı verilir. Her görevin yanında **Başla** ve **Sil** butonları bulunur. Başla dediğinizde geri sayım penceresi açılır ve bu pencerede duraklat/devam et ve vazgeç seçenekleri yer alır; pencere sağ üstten kapatıldığında da sayaç durur.
- **XP ve Seviye Sistemi:** Tamamlanan süreye göre XP kazanılır ve belirli puanlarda seviye atlanır. Seviye atlandıkça odak kristali, seri dondurma hakkı, 2x XP ile Odak Kristali güçlendirmesi ve özel ünvan ödülleri kazanılır.
- **Günlük Seri Takibi:** Gün içinde toplam 60 dakika odaklanma hedefine ulaşıldığında günlük seri artar. Giriş yapılmayan günlerde serinin sıfırlanmaması için seri dondurma hakkı kullanılır, hakkınız yoksa seri sıfırlanır.
- **Odak Kristali Mağazası:** Kazanılan kristallerle 2 saatlik 2x XP (250 kristal), 2 saatlik 2x Odak Kristali (250 kristal), Seri Dondurma Hakkı (250 kristal) ve özel ünvanlar (*Zaman Bükücü* - 1000 kristal, *Kristal Ustası* - 1500 kristal) satın alınabilir.
- **Hesap ve İstatistikler:** Kullanıcı adı ve aktif ünvan düzenlenip kaydedilebilir. Son 7 günlük odaklanma süreleri 180 dakikalık ilerleme çubuklarıyla tablo halinde görüntülenir.

## Proje Yapısı

- `AnaUygulama.java`: Java Swing bileşenleri ve `CardLayout` ile sekmeli arayüzü ve odaklanma sayacı penceresini yönetir. Hover efektleri, sekme vurgusu ve ilerleme çubuğu renklendirmeleri de bu sınıftadır.
- `OyunMotoru.java`: Veritabanı sorgularını, XP/kristal hesaplamalarını, seviye atlama kurallarını, günlük seri kontrolünü ve mağaza işlemlerini yürütür.
- `VeritabaniBaglanti.java`: `gorev_takip_db` MySQL veritabanına JDBC bağlantısını sağlar.
- `Gorev.java`: Görev bilgilerini (`id`, `baslik`, `toplamSaniye`) tutan model sınıfıdır.
- `Kullanici.java`: Kullanıcının verilerini (`ad`, `xp`, `seviye`, `kristal`, `seri`, `dondurma`, `unvan`, `ikiKatXp`, `ikiKatKristal`) tutan model sınıfıdır.
- - `gorev_takip_db.sql`: Uygulamanın çalışması için gereken `gorev_takip_db` veritabanını ve tablolarını oluşturan SQL dosyasıdır.

## Kurulum ve Çalıştırma

Uygulamayı çalıştırmadan önce aşağıdaki adımları tamamlayınız!

1. **Veritabanını Oluşturun:** Depoda yer alan `gorev_takip_db.sql` dosyasını MySQL Workbench (veya kullandığınız MySQL arayüzü) üzerinden içe aktararak `gorev_takip_db` veritabanını ve tablolarını oluşturun.
2. **JDBC Sürücüsünü Ekleyin:** `mysql-connector-j` (`.jar`) kütüphanesini projenin **Build Path** ayarlarına ekleyin.
3. **Veritabanı Bilgilerini Girin:** `VeritabaniBaglanti.java` dosyasını açıp boş bırakılan `KULLANICI` ve `SIFRE` alanlarını kendi MySQL bilgilerinizle doldurun. *(Bu alanları doldurmadan uygulamayı çalıştırmayınız.)*
4. **Başlatın:** `AnaUygulama.java` dosyasını çalıştırarak uygulamayı başlatın.
