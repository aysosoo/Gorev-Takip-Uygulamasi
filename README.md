# Görev Takip Uygulaması

Kullanıcıların belirledikleri sürelerde odaklanarak görev tamamlamasını sağlayan; karşılığında **XP**, **seviye**, **günlük seri** ve **odak kristali** kazandıran oyunlaştırılmış masaüstü görev takip uygulamasıdır. Java Swing arayüzü ve MySQL veritabanı kullanılarak geliştirilmiştir.

---

## Özellikler

* **Görev Yönetimi & Sayaç:** Dakika ve saniye cinsinden görev ekleme, geri sayım sayacı ile odaklanma ve görev silme.
* **XP ve Seviye Sistemi:** Tamamlanan süreye göre kazanılan XP ile seviye atlama ve seviye ödülleri (kristal, seri dondurma hakkı, 2x güçlendirmeler ve ünvanlar).
* **Günlük Seri Takibi:** Günde toplam 60 dakika odaklanma hedefine ulaşıldığında günlük seriyi artırma ve eksik günlerde seri dondurma hakkı kullanımı.
* **Odak Kristali Mağazası:** Kazanılan kristaller ile 2 saatlik 2x XP, 2 saatlik 2x Odak Kristali, Seri Dondurma Hakkı ve özel ünvanlar satın alma.
* **Hesap ve İstatistikler:** Kullanıcı adı ve ünvan düzenleme, son 7 günlük odaklanma sürelerini tablo halinde görüntüleme.

---

## Proje Yapısı

* `AnaUygulama.java`: Java Swing bileşenleri ve `CardLayout` ile çok sekmeli masaüstü arayüzünü yönetir.
* `OyunMotoru.java`: Veritabanı sorgularını, XP/kristal hesaplamalarını, seviye atlama kurallarını ve mağaza işlemlerini yürütür.
* `VeritabaniBaglanti.java`: MySQL veritabanı bağlantısını sağlar.
* `Gorev.java`: Görev bilgilerini (`id`, `baslik`, `toplamSaniye`) tutan model sınıfıdır.
* `Kullanici.java`: Oyuncunun seviye, XP, kristal, seri ve ünvan verilerini tutan model sınıfıdır.

---

## Kurulum ve Çalıştırma (Önemli)

Uygulamayı çalıştırmadan önce aşağıdaki adımları eksiksiz tamamlayınız:

1. **Veritabanını Oluşturun:** Depoda yer alan `.sql` dosyasını MySQL Workbench (veya kullandığınız MySQL arayüzü) üzerinden içe aktararak `gorev_takip_db` veritabanını ve tablolarını oluşturun.
2. **JDBC Sürücüsünü Ekleyin:** `mysql-connector-j` (`.jar`) kütüphanesini projenin **Build Path** ayarlarına ekleyin.
3. **Veritabanı Bilgilerini Girin:** `VeritabaniBaglanti.java` dosyasını açıp boş bırakılan **`KULLANICI`** ve **`SIFRE`** alanlarını kendi MySQL bilgilerinizle doldurun. *(Bu alanları doldurmadan uygulamayı çalıştırmayınız.)*
4. **Başlatın:** `AnaUygulama.java` dosyasını çalıştırarak uygulamayı başlatın.
