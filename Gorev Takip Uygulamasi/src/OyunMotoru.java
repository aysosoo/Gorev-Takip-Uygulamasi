import java.sql.*;
import java.util.ArrayList;

public class OyunMotoru {

    public OyunMotoru() {
        try (Connection baglanti = VeritabaniBaglanti.baglan()) {
            sorguCalistir(baglanti, "INSERT IGNORE INTO sahip_olunanlar (tur, deger) VALUES ('UNVAN', 'Yeni Başlayan')");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int gerekenXp(int seviye) {
        return seviye * 50;
    }

    public String sayiYaz(double sayi) {
        double yuvarlanmis = Math.round(sayi * 100.0) / 100.0;
        if (yuvarlanmis == (int) yuvarlanmis) {
            return String.valueOf((int) yuvarlanmis);
        }
        return String.valueOf(yuvarlanmis);
    }

    private void sorguCalistir(Connection baglanti, String sql) throws SQLException {
        Statement ifade = baglanti.createStatement();
        ifade.executeUpdate(sql);
    }

    public Kullanici kullaniciGetir() {
        try (Connection baglanti = VeritabaniBaglanti.baglan()) {
            Statement ifade = baglanti.createStatement();
            ResultSet seriSonuc = ifade.executeQuery("SELECT seri_gun, seri_dondurma, DATEDIFF(CURDATE(), son_seri_tarihi) AS gun_farki FROM kullanici WHERE id = 1");
            if (seriSonuc.next() && seriSonuc.getInt("seri_gun") > 0 && seriSonuc.getObject("gun_farki") != null && seriSonuc.getInt("gun_farki") > 1) {
                if (seriSonuc.getInt("seri_dondurma") > 0) {
                    sorguCalistir(baglanti, "UPDATE kullanici SET seri_dondurma = seri_dondurma - 1, son_seri_tarihi = DATE_SUB(CURDATE(), INTERVAL 1 DAY) WHERE id = 1");
                } else {
                    sorguCalistir(baglanti, "UPDATE kullanici SET seri_gun = 0 WHERE id = 1");
                }
            }

            ResultSet kullaniciSonuc = ifade.executeQuery("SELECT *, (iki_kat_xp_bitis > NOW()) AS xp_aktif, (iki_kat_kristal_bitis > NOW()) AS kristal_aktif FROM kullanici WHERE id = 1");
            if (kullaniciSonuc.next()) {
                String unvan = kullaniciSonuc.getString("aktif_unvan");
                if (unvan == null || unvan.isEmpty()) unvan = "Yeni Başlayan";

                return new Kullanici(
                    kullaniciSonuc.getString("kullanici_adi"),
                    kullaniciSonuc.getDouble("xp"),
                    kullaniciSonuc.getInt("seviye"),
                    kullaniciSonuc.getDouble("odak_kristali"),
                    kullaniciSonuc.getInt("seri_gun"),
                    kullaniciSonuc.getInt("seri_dondurma"),
                    unvan,
                    kullaniciSonuc.getInt("xp_aktif") == 1,
                    kullaniciSonuc.getInt("kristal_aktif") == 1
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Kullanici("Kullanıcı", 0, 1, 120, 0, 1, "Yeni Başlayan", false, false);
    }

    public void gorevEkle(String baslik, int toplamSaniye) {
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             PreparedStatement hazirSorgu = baglanti.prepareStatement("INSERT INTO gorevler (baslik, sure_dakika) VALUES (?, ?)")) {
            hazirSorgu.setString(1, baslik);
            hazirSorgu.setInt(2, toplamSaniye);
            hazirSorgu.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Gorev> gorevleriGetir() {
        ArrayList<Gorev> gorevListesi = new ArrayList<>();
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             Statement ifade = baglanti.createStatement();
             ResultSet sonuc = ifade.executeQuery("SELECT id, baslik, sure_dakika FROM gorevler ORDER BY id DESC")) {
            while (sonuc.next()) {
                gorevListesi.add(new Gorev(sonuc.getInt("id"), sonuc.getString("baslik"), sonuc.getInt("sure_dakika")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return gorevListesi;
    }

    public void gorevSil(int gorevId) {
        try (Connection baglanti = VeritabaniBaglanti.baglan()) {
            sorguCalistir(baglanti, "DELETE FROM gorevler WHERE id = " + gorevId);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public String goreviTamamla(int gorevId, int toplamSaniye) {
        String bildirimMesaji = "";
        try (Connection baglanti = VeritabaniBaglanti.baglan()) {
            sorguCalistir(baglanti, "DELETE FROM gorevler WHERE id = " + gorevId);

            Kullanici kullanici = kullaniciGetir();
            double odakDakika = toplamSaniye / 60.0;
            double kazanilanXp = odakDakika * (kullanici.isIkiKatXp() ? 2 : 1);
            double kazanilanKristal = odakDakika * (kullanici.isIkiKatKristal() ? 2 : 1);

            double toplamXp = kullanici.getXp() + kazanilanXp;
            int seviye = kullanici.getSeviye();
            double toplamKristal = kullanici.getKristal() + kazanilanKristal;
            int dondurmaHakki = kullanici.getDondurma();

            bildirimMesaji = "Görev Tamamlandı!\n+" + sayiYaz(kazanilanXp) + " XP ve +" + sayiYaz(kazanilanKristal) + " Odak Kristali kazandın.";

            while (seviye < 150 && toplamXp >= gerekenXp(seviye)) {
                toplamXp -= gerekenXp(seviye);
                seviye++;
                bildirimMesaji += "\n\n🎉 Tebrikler! Seviye " + seviye + " oldun!";

                switch (seviye) {
                    case 2: toplamKristal += 25; bildirimMesaji += "\nÖdül: +25 Odak Kristali"; break;
                    case 3: dondurmaHakki++; bildirimMesaji += "\nÖdül: +1 Seri Dondurma Hakkı"; break;
                    case 4: toplamKristal += 40; bildirimMesaji += "\nÖdül: +40 Odak Kristali"; break;
                    case 5: toplamKristal += 50; sorguCalistir(baglanti, "INSERT IGNORE INTO sahip_olunanlar (tur, deger) VALUES ('UNVAN', 'Planlı Öğrenci')"); bildirimMesaji += "\nÖdül: 🏅 'Planlı Öğrenci' Ünvanı & +50 Odak Kristali"; break;
                    case 6: sorguCalistir(baglanti, "UPDATE kullanici SET iki_kat_xp_bitis = DATE_ADD(NOW(), INTERVAL 1 DAY) WHERE id = 1"); bildirimMesaji += "\nÖdül: ⚡ 24 Saat Boyunca 2x XP"; break;
                    case 7: toplamKristal += 60; bildirimMesaji += "\nÖdül: +60 Odak Kristali"; break;
                    case 8: dondurmaHakki++; toplamKristal += 40; bildirimMesaji += "\nÖdül: +1 Seri Dondurma Hakkı & +40 Odak Kristali"; break;
                    case 9: sorguCalistir(baglanti, "UPDATE kullanici SET iki_kat_kristal_bitis = DATE_ADD(NOW(), INTERVAL 1 DAY) WHERE id = 1"); bildirimMesaji += "\nÖdül: 💠 24 Saat Boyunca 2x Odak Kristali"; break;
                    case 10: toplamKristal += 100; sorguCalistir(baglanti, "INSERT IGNORE INTO sahip_olunanlar (tur, deger) VALUES ('UNVAN', 'Odak Ustası')"); bildirimMesaji += "\nÖdül: 🏅 'Odak Ustası' Ünvanı & +100 Odak Kristali"; break;
                    default: if (seviye > 10 && seviye % 5 == 0) { toplamKristal += 150; dondurmaHakki++; bildirimMesaji += "\nÖdül: +150 Odak Kristali & +1 Seri Dondurma Hakkı"; }
                }
            }

            PreparedStatement guncelleSorgu = baglanti.prepareStatement("UPDATE kullanici SET xp=?, seviye=?, odak_kristali=?, seri_dondurma=? WHERE id=1");
            guncelleSorgu.setDouble(1, Math.round(toplamXp * 100.0) / 100.0);
            guncelleSorgu.setInt(2, seviye);
            guncelleSorgu.setDouble(3, Math.round(toplamKristal * 100.0) / 100.0);
            guncelleSorgu.setInt(4, dondurmaHakki);
            guncelleSorgu.executeUpdate();

            Statement ifade = baglanti.createStatement();
            ResultSet gunSonuc = ifade.executeQuery("SELECT toplam_dakika, seri_kazanildi FROM gunluk_odak WHERE tarih = CURDATE()");
            if (gunSonuc.next()) {
                double yeniToplamDakika = gunSonuc.getDouble("toplam_dakika") + odakDakika;
                PreparedStatement gunGuncelle = baglanti.prepareStatement("UPDATE gunluk_odak SET toplam_dakika = ? WHERE tarih = CURDATE()");
                gunGuncelle.setDouble(1, yeniToplamDakika);
                gunGuncelle.executeUpdate();

                if (yeniToplamDakika >= 60.0 && gunSonuc.getInt("seri_kazanildi") == 0) {
                    sorguCalistir(baglanti, "UPDATE gunluk_odak SET seri_kazanildi = 1 WHERE tarih = CURDATE()");
                    sorguCalistir(baglanti, "UPDATE kullanici SET seri_gun = seri_gun + 1, son_seri_tarihi = CURDATE() WHERE id = 1");
                    bildirimMesaji += "\n\n🔥 Günlük 1 saat hedefine ulaştın! Serin " + (kullanici.getSeri() + 1) + " gün oldu!";
                }
            } else {
                int seriKazanildi = (odakDakika >= 60.0) ? 1 : 0;
                PreparedStatement gunEkle = baglanti.prepareStatement("INSERT INTO gunluk_odak (tarih, toplam_dakika, seri_kazanildi) VALUES (CURDATE(), ?, ?)");
                gunEkle.setDouble(1, odakDakika);
                gunEkle.setInt(2, seriKazanildi);
                gunEkle.executeUpdate();

                if (seriKazanildi == 1) {
                    sorguCalistir(baglanti, "UPDATE kullanici SET seri_gun = seri_gun + 1, son_seri_tarihi = CURDATE() WHERE id = 1");
                    bildirimMesaji += "\n\n🔥 Günlük 1 saat hedefine ulaştın! Serin " + (kullanici.getSeri() + 1) + " gün oldu!";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bildirimMesaji;
    }

    public double bugunOdakGetir() {
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             Statement ifade = baglanti.createStatement();
             ResultSet sonuc = ifade.executeQuery("SELECT toplam_dakika FROM gunluk_odak WHERE tarih = CURDATE()")) {
            if (sonuc.next()) return sonuc.getDouble("toplam_dakika");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public ArrayList<String[]> haftalikOdakGetir() {
        ArrayList<String[]> haftalikListe = new ArrayList<>();
        long birGunMilisaniye = 24L * 60 * 60 * 1000;
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             PreparedStatement hazirSorgu = baglanti.prepareStatement("SELECT toplam_dakika FROM gunluk_odak WHERE tarih = ?")) {
            for (int gun = 6; gun >= 0; gun--) {
                Date tarih = new Date(System.currentTimeMillis() - (gun * birGunMilisaniye));
                hazirSorgu.setDate(1, tarih);
                ResultSet sonuc = hazirSorgu.executeQuery();
                double dakika = sonuc.next() ? sonuc.getDouble("toplam_dakika") : 0;
                int toplamSaniye = (int) Math.round(dakika * 60);
                String sureMetni = (toplamSaniye / 3600) + " saat " + ((toplamSaniye % 3600) / 60) + " dk " + (toplamSaniye % 60) + " sn";
                haftalikListe.add(new String[]{tarih.toString(), sureMetni, String.valueOf((int) Math.round(dakika))});
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return haftalikListe;
    }

    public String satinAl(String tur, String deger, int fiyat) {
        try (Connection baglanti = VeritabaniBaglanti.baglan()) {
            double mevcutKristal = kullaniciGetir().getKristal();
            if (mevcutKristal < fiyat) return "Yetersiz Odak Kristali! (" + fiyat + " Kristal gerekiyor)";

            switch (tur) {
                case "2X_XP": sorguCalistir(baglanti, "UPDATE kullanici SET iki_kat_xp_bitis = DATE_ADD(NOW(), INTERVAL 2 HOUR) WHERE id = 1"); break;
                case "2X_KRISTAL": sorguCalistir(baglanti, "UPDATE kullanici SET iki_kat_kristal_bitis = DATE_ADD(NOW(), INTERVAL 2 HOUR) WHERE id = 1"); break;
                case "SERI_DONDURMA": sorguCalistir(baglanti, "UPDATE kullanici SET seri_dondurma = seri_dondurma + 1 WHERE id = 1"); break;
                case "UNVAN":
                    PreparedStatement kontrolSorgu = baglanti.prepareStatement("SELECT id FROM sahip_olunanlar WHERE tur='UNVAN' AND deger=?");
                    kontrolSorgu.setString(1, deger);
                    if (kontrolSorgu.executeQuery().next()) return "Bu ünvana zaten sahipsin!";
                    PreparedStatement ekleSorgu = baglanti.prepareStatement("INSERT INTO sahip_olunanlar (tur, deger) VALUES ('UNVAN', ?)");
                    ekleSorgu.setString(1, deger);
                    ekleSorgu.executeUpdate();
            }
            sorguCalistir(baglanti, "UPDATE kullanici SET odak_kristali = " + (Math.round((mevcutKristal - fiyat) * 100.0) / 100.0) + " WHERE id = 1");
            return "BASARILI";
        } catch (SQLException e) {
            e.printStackTrace();
            return "Veritabanı hatası.";
        }
    }

    public ArrayList<String> unvanlariGetir() {
        ArrayList<String> unvanListesi = new ArrayList<>();
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             Statement ifade = baglanti.createStatement();
             ResultSet sonuc = ifade.executeQuery("SELECT deger FROM sahip_olunanlar WHERE tur = 'UNVAN' ORDER BY id ASC")) {
            while (sonuc.next()) unvanListesi.add(sonuc.getString("deger"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if (unvanListesi.isEmpty()) unvanListesi.add("Yeni Başlayan");
        return unvanListesi;
    }

    public void profilGuncelle(String yeniAd, String secilenUnvan) {
        try (Connection baglanti = VeritabaniBaglanti.baglan();
             PreparedStatement hazirSorgu = baglanti.prepareStatement("UPDATE kullanici SET kullanici_adi = ?, aktif_unvan = ? WHERE id = 1")) {
            hazirSorgu.setString(1, yeniAd);
            hazirSorgu.setString(2, secilenUnvan != null ? secilenUnvan : "Yeni Başlayan");
            hazirSorgu.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}