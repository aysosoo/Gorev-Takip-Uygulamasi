import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AnaUygulama extends JFrame {

    private OyunMotoru oyunMotoru = new OyunMotoru();
    private CardLayout sayfaDuzeni = new CardLayout();
    private JPanel ortaPanel = new JPanel(sayfaDuzeni);

    private JLabel kullaniciYazisi, seviyeYazisi, kristalYazisi, ustSeriYazisi, guclendirmeYazisi;
    private JProgressBar xpCubugu = new JProgressBar();

    private JTextField gorevAdiKutusu = new JTextField(18);
    private JSpinner dakikaSecici = new JSpinner(new SpinnerNumberModel(15, 0, 1440, 1));
    private JSpinner saniyeSecici = new JSpinner(new SpinnerNumberModel(0, 0, 59, 1));
    private JPanel yapilacaklarPaneli = new JPanel();

    private JLabel buyukSeriYazisi, bugunOdakYazisi, dondurmaHakkiYazisi;
    private JProgressBar odakCubugu = new JProgressBar(0, 60);

    private JTextField kullaniciAdiKutusu = new JTextField();
    private JComboBox<String> unvanSecici = new JComboBox<>();
    private DefaultTableModel haftalikTabloModeli = new DefaultTableModel(new String[]{"Tarih", "Odaklanma Süresi"}, 0);

    private int kalanSaniye;
    private Timer geriSayimSayaci;

    public AnaUygulama() {
        setTitle("Odak & Görev Takip");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        add(ustPanelOlustur(), BorderLayout.NORTH);

        ortaPanel.add(gorevEkrani(), "GOREVLER");
        ortaPanel.add(seriEkrani(), "SERI");
        ortaPanel.add(magazaEkrani(), "MAGAZA");
        ortaPanel.add(hesapEkrani(), "HESAP");
        add(ortaPanel, BorderLayout.CENTER);

        JPanel altMenuPaneli = new JPanel(new GridLayout(1, 4, 4, 0));
        altMenuPaneli.setBackground(new Color(30, 41, 59));
        altMenuPaneli.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        altMenuPaneli.add(menuButonu("Görevler", "GOREVLER"));
        altMenuPaneli.add(menuButonu("Seri & Odak", "SERI"));
        altMenuPaneli.add(menuButonu("Mağaza", "MAGAZA"));
        altMenuPaneli.add(menuButonu("Hesap", "HESAP"));
        add(altMenuPaneli, BorderLayout.SOUTH);

        ekraniYenile();
    }

    private JButton menuButonu(String baslik, String sayfaAdi) {
        JButton dugme = butonOlustur(baslik, new Color(51, 65, 85));
        dugme.addActionListener(e -> {
            ekraniYenile();
            sayfaDuzeni.show(ortaPanel, sayfaAdi);
        });
        return dugme;
    }

    private JButton butonOlustur(String yazi, Color renk) {
        JButton dugme = new JButton(yazi);
        dugme.setBackground(renk);
        dugme.setForeground(Color.WHITE);
        dugme.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
        dugme.setFocusPainted(false);
        return dugme;
    }

    private JLabel etiketOlustur(String yazi, int boyut, boolean kalin, Color renk) {
        JLabel etiket = new JLabel(yazi, SwingConstants.CENTER);
        etiket.setFont(new Font(Font.DIALOG, kalin ? Font.BOLD : Font.PLAIN, boyut));
        if (renk != null) etiket.setForeground(renk);
        etiket.setAlignmentX(CENTER_ALIGNMENT);
        return etiket;
    }

    private JPanel ustPanelOlustur() {
        JPanel ustPanel = new JPanel(new BorderLayout(8, 6));
        ustPanel.setBackground(new Color(30, 41, 59));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        kullaniciYazisi = etiketOlustur("👤 Kullanıcı", 15, true, Color.WHITE);
        guclendirmeYazisi = etiketOlustur("", 12, true, new Color(125, 211, 252));
        ustSeriYazisi = etiketOlustur("🔥 0 Gün", 14, true, new Color(251, 146, 60));
        kristalYazisi = etiketOlustur("💠 120 Odak Kristali", 14, true, new Color(56, 189, 248));

        JPanel sagBilgiPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        sagBilgiPaneli.setOpaque(false);
        sagBilgiPaneli.add(guclendirmeYazisi);
        sagBilgiPaneli.add(ustSeriYazisi);
        sagBilgiPaneli.add(kristalYazisi);

        JPanel xpSatiri = new JPanel(new BorderLayout(10, 0));
        xpSatiri.setOpaque(false);
        seviyeYazisi = etiketOlustur("Seviye 1", 13, true, new Color(147, 197, 253));
        xpCubugu.setStringPainted(true);
        xpCubugu.setForeground(new Color(34, 197, 94));
        xpSatiri.add(seviyeYazisi, BorderLayout.WEST);
        xpSatiri.add(xpCubugu, BorderLayout.CENTER);

        ustPanel.add(kullaniciYazisi, BorderLayout.WEST);
        ustPanel.add(sagBilgiPaneli, BorderLayout.EAST);
        ustPanel.add(xpSatiri, BorderLayout.SOUTH);
        return ustPanel;
    }

    private JPanel gorevEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(10, 10));
        anaPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        JPanel eklemeFormu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        eklemeFormu.setBorder(BorderFactory.createTitledBorder("Yeni Görev Ekle"));
        JButton ekleButonu = butonOlustur("+ Ekle", new Color(37, 99, 235));
        ekleButonu.addActionListener(e -> {
            int toplamSaniye = (int) dakikaSecici.getValue() * 60 + (int) saniyeSecici.getValue();
            if (!gorevAdiKutusu.getText().trim().isEmpty() && toplamSaniye > 0) {
                oyunMotoru.gorevEkle(gorevAdiKutusu.getText().trim(), toplamSaniye);
                gorevAdiKutusu.setText("");
                ekraniYenile();
            }
        });
        eklemeFormu.add(new JLabel("Görev:")); eklemeFormu.add(gorevAdiKutusu);
        eklemeFormu.add(new JLabel("Dk:")); eklemeFormu.add(dakikaSecici);
        eklemeFormu.add(new JLabel("Sn:")); eklemeFormu.add(saniyeSecici);
        eklemeFormu.add(ekleButonu);

        yapilacaklarPaneli.setLayout(new BoxLayout(yapilacaklarPaneli, BoxLayout.Y_AXIS));
        JScrollPane kaydirmaAlani = new JScrollPane(yapilacaklarPaneli);
        kaydirmaAlani.setBorder(BorderFactory.createTitledBorder("Yapılacak Görevler"));

        anaPanel.add(eklemeFormu, BorderLayout.NORTH);
        anaPanel.add(kaydirmaAlani, BorderLayout.CENTER);
        return anaPanel;
    }

    private JPanel seriEkrani() {
        JPanel anaPanel = new JPanel();
        anaPanel.setLayout(new BoxLayout(anaPanel, BoxLayout.Y_AXIS));
        anaPanel.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));

        buyukSeriYazisi = etiketOlustur("0 Günlük Seri", 28, true, null);
        bugunOdakYazisi = etiketOlustur("Bugünkü Odaklanma: 0 / 60 dk", 16, true, null);
        dondurmaHakkiYazisi = etiketOlustur("❄️ Seri Dondurma Hakkı: 1", 16, true, new Color(2, 132, 199));

        odakCubugu.setMaximumSize(new Dimension(450, 28));
        odakCubugu.setStringPainted(true);
        odakCubugu.setForeground(new Color(234, 88, 12));

        anaPanel.add(etiketOlustur("🔥", 64, false, new Color(251, 146, 60)));
        anaPanel.add(buyukSeriYazisi);
        anaPanel.add(etiketOlustur("Günde toplam 60 dakika odaklanarak serini devam ettir!", 14, false, null));
        anaPanel.add(Box.createVerticalStrut(30));
        anaPanel.add(bugunOdakYazisi);
        anaPanel.add(Box.createVerticalStrut(10));
        anaPanel.add(odakCubugu);
        anaPanel.add(Box.createVerticalStrut(30));
        anaPanel.add(dondurmaHakkiYazisi);
        return anaPanel;
    }

    private JPanel magazaEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(10, 10));
        anaPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        anaPanel.add(etiketOlustur("💠 Odak Kristali Mağazası", 17, true, new Color(2, 132, 199)), BorderLayout.NORTH);

        JPanel urunListesiPaneli = new JPanel(new GridLayout(0, 2, 10, 10));
        urunListesiPaneli.add(urunKarti("⚡ 2 Saat 2x XP", "2 saat boyunca 2 kat XP kazan", "2X_XP", "2X_XP", 250));
        urunListesiPaneli.add(urunKarti("💠 2 Saat 2x Odak Kristali", "2 saat boyunca 2 kat kristal kazan", "2X_KRISTAL", "2X_KRISTAL", 250));
        urunListesiPaneli.add(urunKarti("❄️ Seri Dondurma Hakkı", "Seriyi korur", "SERI_DONDURMA", "SERI_DONDURMA", 250));
        urunListesiPaneli.add(urunKarti("🏅 Ünvan: Zaman Bükücü", "", "UNVAN", "Zaman Bükücü", 1000));
        urunListesiPaneli.add(urunKarti("🏅 Ünvan: Kristal Ustası", "", "UNVAN", "Kristal Ustası", 1500));

        anaPanel.add(new JScrollPane(urunListesiPaneli), BorderLayout.CENTER);
        return anaPanel;
    }

    private JPanel urunKarti(String urunAdi, String aciklama, String tur, String deger, int fiyat) {
        JPanel urunKartPaneli = new JPanel(new BorderLayout(5, 5));
        urunKartPaneli.setBackground(Color.WHITE);
        urunKartPaneli.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton satinAlButonu = butonOlustur("💠 " + fiyat + " Kristal - Satın Al", new Color(2, 132, 199));
        satinAlButonu.addActionListener(e -> {
            String sonuc = oyunMotoru.satinAl(tur, deger, fiyat);
            JOptionPane.showMessageDialog(this, "BASARILI".equals(sonuc) ? urunAdi + " satın alındı!" : sonuc);
            ekraniYenile();
        });

        urunKartPaneli.add(new JLabel(urunAdi), BorderLayout.NORTH);
        urunKartPaneli.add(new JLabel(aciklama), BorderLayout.CENTER);
        urunKartPaneli.add(satinAlButonu, BorderLayout.SOUTH);
        return urunKartPaneli;
    }

    private JPanel hesapEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(12, 12));
        anaPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel profilPaneli = new JPanel(new BorderLayout(15, 10));
        profilPaneli.setBackground(Color.WHITE);
        profilPaneli.setBorder(BorderFactory.createTitledBorder("Profil Ayarları"));

        JPanel bilgiFormu = new JPanel(new GridLayout(2, 2, 6, 6));
        bilgiFormu.setOpaque(false);
        bilgiFormu.add(new JLabel("Kullanıcı Adı:")); bilgiFormu.add(kullaniciAdiKutusu);
        bilgiFormu.add(new JLabel("Ünvan:")); bilgiFormu.add(unvanSecici);

        JButton kaydetButonu = butonOlustur("Değişiklikleri Kaydet", new Color(37, 99, 235));
        kaydetButonu.addActionListener(e -> {
            String yeniAd = kullaniciAdiKutusu.getText().trim().isEmpty() ? "Kullanıcı" : kullaniciAdiKutusu.getText().trim();
            oyunMotoru.profilGuncelle(yeniAd, (String) unvanSecici.getSelectedItem());
            ekraniYenile();
        });

        profilPaneli.add(etiketOlustur("👤", 52, false, null), BorderLayout.WEST);
        profilPaneli.add(bilgiFormu, BorderLayout.CENTER);
        profilPaneli.add(kaydetButonu, BorderLayout.SOUTH);

        JTable odakTablosu = new JTable(haftalikTabloModeli);
        odakTablosu.setEnabled(false);
        odakTablosu.setRowHeight(24);

        JScrollPane tabloKaydirmaAlani = new JScrollPane(odakTablosu);
        tabloKaydirmaAlani.setBorder(BorderFactory.createTitledBorder("Son 7 Günlük Odaklanma Tablosu"));

        anaPanel.add(profilPaneli, BorderLayout.NORTH);
        anaPanel.add(tabloKaydirmaAlani, BorderLayout.CENTER);
        return anaPanel;
    }

    private void ekraniYenile() {
        Kullanici kullanici = oyunMotoru.kullaniciGetir();
        int gerekenXp = oyunMotoru.gerekenXp(kullanici.getSeviye());

        kullaniciYazisi.setText("👤 " + kullanici.getAd() + " [" + kullanici.getUnvan() + "]");
        kristalYazisi.setText("💠 " + oyunMotoru.sayiYaz(kullanici.getKristal()) + " Odak Kristali");
        ustSeriYazisi.setText("🔥 " + kullanici.getSeri() + " Gün");
        guclendirmeYazisi.setText((kullanici.isIkiKatXp() ? "[⚡2x XP] " : "") + (kullanici.isIkiKatKristal() ? "[💠2x Kristal]" : ""));

        seviyeYazisi.setText("Seviye " + kullanici.getSeviye());
        xpCubugu.setMaximum(gerekenXp * 100);
        xpCubugu.setValue((int) Math.round(kullanici.getXp() * 100));
        xpCubugu.setString(oyunMotoru.sayiYaz(kullanici.getXp()) + " / " + gerekenXp + " XP");

        yapilacaklarPaneli.removeAll();
        for (Gorev gorev : oyunMotoru.gorevleriGetir()) {
            int toplamSaniye = gorev.getToplamSaniye();
            JPanel gorevSatiri = new JPanel(new BorderLayout(8, 5));
            gorevSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            gorevSatiri.setBackground(Color.WHITE);
            gorevSatiri.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

            JButton baslaButonu = butonOlustur("Başla", new Color(22, 163, 74));
            baslaButonu.addActionListener(e -> sayacPenceresiAc(gorev));

            JButton silButonu = butonOlustur("Sil", new Color(220, 38, 38));
            silButonu.addActionListener(e -> { oyunMotoru.gorevSil(gorev.getId()); ekraniYenile(); });

            JPanel sagButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
            sagButonlar.setOpaque(false);
            sagButonlar.add(baslaButonu);
            sagButonlar.add(silButonu);

            gorevSatiri.add(new JLabel(gorev.getBaslik() + " (" + (toplamSaniye / 60) + " dk " + (toplamSaniye % 60) + " sn)"), BorderLayout.CENTER);
            gorevSatiri.add(sagButonlar, BorderLayout.EAST);
            yapilacaklarPaneli.add(gorevSatiri);
        }
        yapilacaklarPaneli.revalidate();
        yapilacaklarPaneli.repaint();

        double bugunDakika = oyunMotoru.bugunOdakGetir();
        buyukSeriYazisi.setText(kullanici.getSeri() + " Günlük Seri");
        bugunOdakYazisi.setText("Bugünkü Odaklanma: " + oyunMotoru.sayiYaz(bugunDakika) + " / 60 dk");
        odakCubugu.setValue((int) Math.min(60, Math.round(bugunDakika)));
        odakCubugu.setString(oyunMotoru.sayiYaz(bugunDakika) + " / 60 dk");
        dondurmaHakkiYazisi.setText("❄️ Sahip Olunan Seri Dondurma Hakkı: " + kullanici.getDondurma());

        kullaniciAdiKutusu.setText(kullanici.getAd());
        unvanSecici.removeAllItems();
        for (String unvan : oyunMotoru.unvanlariGetir()) unvanSecici.addItem(unvan);
        unvanSecici.setSelectedItem(kullanici.getUnvan());

        haftalikTabloModeli.setRowCount(0);
        for (String[] gunSatiri : oyunMotoru.haftalikOdakGetir()) haftalikTabloModeli.addRow(gunSatiri);
    }

    private void sayacPenceresiAc(Gorev gorev) {
        JDialog sayacPenceresi = new JDialog(this, "Odaklanma Sayacı", true);
        sayacPenceresi.setSize(350, 230);
        sayacPenceresi.setLocationRelativeTo(this);
        sayacPenceresi.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        sayacPenceresi.getContentPane().setBackground(new Color(30, 41, 59));

        kalanSaniye = gorev.getToplamSaniye();
        JLabel sureYazisi = etiketOlustur(String.format("%02d:%02d", kalanSaniye / 60, kalanSaniye % 60), 48, true, new Color(56, 189, 248));

        geriSayimSayaci = new Timer(1000, e -> {
            kalanSaniye--;
            sureYazisi.setText(String.format("%02d:%02d", kalanSaniye / 60, kalanSaniye % 60));
            if (kalanSaniye <= 0) {
                geriSayimSayaci.stop();
                sayacPenceresi.dispose();
                String sonucMesaji = oyunMotoru.goreviTamamla(gorev.getId(), gorev.getToplamSaniye());
                ekraniYenile();
                JOptionPane.showMessageDialog(this, sonucMesaji, "Görev Tamamlandı!", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton duraklatButonu = butonOlustur("Duraklat", new Color(234, 179, 8));
        duraklatButonu.setForeground(Color.BLACK);
        duraklatButonu.addActionListener(e -> {
            if (geriSayimSayaci.isRunning()) { geriSayimSayaci.stop(); duraklatButonu.setText("Devam Et"); }
            else { geriSayimSayaci.start(); duraklatButonu.setText("Duraklat"); }
        });

        JButton vazgecButonu = butonOlustur("Vazgeç", new Color(220, 38, 38));
        vazgecButonu.addActionListener(e -> { geriSayimSayaci.stop(); sayacPenceresi.dispose(); });

        JPanel kontrolPaneli = new JPanel();
        kontrolPaneli.setOpaque(false);
        kontrolPaneli.add(duraklatButonu);
        kontrolPaneli.add(vazgecButonu);

        sayacPenceresi.add(etiketOlustur(gorev.getBaslik(), 16, true, Color.WHITE), BorderLayout.NORTH);
        sayacPenceresi.add(sureYazisi, BorderLayout.CENTER);
        sayacPenceresi.add(kontrolPaneli, BorderLayout.SOUTH);

        geriSayimSayaci.start();
        sayacPenceresi.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AnaUygulama().setVisible(true));
    }
}