import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicProgressBarUI;

public class AnaUygulama extends JFrame {

    private OyunMotoru oyunMotoru = new OyunMotoru();
    private CardLayout sayfaDuzeni = new CardLayout();
    private JPanel ortaPanel = new JPanel(sayfaDuzeni);

    private Color arkaPlanRengi = new Color(241, 245, 249);
    private Color koyuPanelRengi = new Color(15, 23, 42);
    private Color pasifSekmeRengi = new Color(51, 65, 85);
    private Color aktifSekmeRengi = new Color(37, 99, 235);
    private Color kartKenarRengi = new Color(226, 232, 240);

    private JButton btnGorevler, btnSeri, btnMagaza, btnHesap;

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
    private JPanel haftalikOdakPaneli = new JPanel(new GridLayout(7, 1, 0, 10));

    private int kalanSaniye;
    private Timer geriSayimSayaci;

    public AnaUygulama() {
        setTitle("Görev Takip Uygulaması");
        setSize(860, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(arkaPlanRengi);

        add(ustPanelOlustur(), BorderLayout.NORTH);

        ortaPanel.setBackground(arkaPlanRengi);
        ortaPanel.add(gorevEkrani(), "GOREVLER");
        ortaPanel.add(seriEkrani(), "SERI");
        ortaPanel.add(magazaEkrani(), "MAGAZA");
        ortaPanel.add(hesapEkrani(), "HESAP");
        add(ortaPanel, BorderLayout.CENTER);

        JPanel altMenuPaneli = new JPanel(new GridLayout(1, 4, 8, 0));
        altMenuPaneli.setBackground(koyuPanelRengi);
        altMenuPaneli.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        btnGorevler = menuButonu("📋 Görevler", "GOREVLER");
        btnSeri = menuButonu("🔥 Seri & Odak", "SERI");
        btnMagaza = menuButonu("💠 Mağaza", "MAGAZA");
        btnHesap = menuButonu("👤 Hesap", "HESAP");

        altMenuPaneli.add(btnGorevler);
        altMenuPaneli.add(btnSeri);
        altMenuPaneli.add(btnMagaza);
        altMenuPaneli.add(btnHesap);
        add(altMenuPaneli, BorderLayout.SOUTH);

        sekmeVurgula(btnGorevler);
        ekraniYenile();
    }

    private Border kartCercevesi(int ustAlt, int sagSol) {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(kartKenarRengi, 1),
            BorderFactory.createEmptyBorder(ustAlt, sagSol, ustAlt, sagSol)
        );
    }

    private void cubukRenklendir(JProgressBar cubuk, Color dolguRengi, Color arkaPlan) {
        cubuk.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionForeground() { return Color.BLACK; }
            @Override
            protected Color getSelectionBackground() { return Color.BLACK; }
        });
        cubuk.setForeground(dolguRengi);
        cubuk.setBackground(arkaPlan);
        cubuk.setBorderPainted(false);
    }

    private JButton menuButonu(String baslik, String sayfaAdi) {
        JButton dugme = butonOlustur(baslik, pasifSekmeRengi);
        dugme.setPreferredSize(new Dimension(0, 38));
        dugme.addActionListener(e -> {
            sekmeVurgula(dugme);
            ekraniYenile();
            sayfaDuzeni.show(ortaPanel, sayfaAdi);
        });
        return dugme;
    }

    private void sekmeVurgula(JButton seciliButon) {
        JButton[] sekmeler = {btnGorevler, btnSeri, btnMagaza, btnHesap};
        for (JButton sekme : sekmeler) {
            Color hedefRenk = (sekme == seciliButon) ? aktifSekmeRengi : pasifSekmeRengi;
            sekme.putClientProperty("temelRenk", hedefRenk);
            sekme.setBackground(sekme.getModel().isRollover() ? hedefRenk.darker() : hedefRenk);
        }
    }

    private JButton butonOlustur(String yazi, Color renk) {
        JButton dugme = new JButton(yazi);
        dugme.setBackground(renk);
        dugme.setForeground(Color.WHITE);
        dugme.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
        dugme.setFocusPainted(false);
        dugme.setOpaque(true);
        dugme.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dugme.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        dugme.putClientProperty("temelRenk", renk);

        dugme.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                Color temel = (Color) dugme.getClientProperty("temelRenk");
                dugme.setBackground(temel.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                Color temel = (Color) dugme.getClientProperty("temelRenk");
                dugme.setBackground(temel);
            }
        });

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
        JPanel ustPanel = new JPanel(new BorderLayout(10, 10));
        ustPanel.setBackground(koyuPanelRengi);
        ustPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        kullaniciYazisi = etiketOlustur("👤 Kullanıcı", 16, true, Color.WHITE);
        guclendirmeYazisi = etiketOlustur("", 12, true, new Color(125, 211, 252));
        ustSeriYazisi = etiketOlustur("🔥 0 Gün", 14, true, new Color(251, 146, 60));
        kristalYazisi = etiketOlustur("💠 120 Odak Kristali", 14, true, new Color(56, 189, 248));

        JPanel sagBilgiPaneli = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        sagBilgiPaneli.setOpaque(false);
        sagBilgiPaneli.add(guclendirmeYazisi);
        sagBilgiPaneli.add(ustSeriYazisi);
        sagBilgiPaneli.add(kristalYazisi);

        JPanel xpSatiri = new JPanel(new BorderLayout(12, 0));
        xpSatiri.setOpaque(false);
        seviyeYazisi = etiketOlustur("Seviye 1", 13, true, new Color(147, 197, 253));
        xpCubugu.setPreferredSize(new Dimension(0, 22));
        xpCubugu.setStringPainted(true);
        xpCubugu.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
        cubukRenklendir(xpCubugu, new Color(34, 197, 94), new Color(226, 232, 240));
        xpSatiri.add(seviyeYazisi, BorderLayout.WEST);
        xpSatiri.add(xpCubugu, BorderLayout.CENTER);

        ustPanel.add(kullaniciYazisi, BorderLayout.WEST);
        ustPanel.add(sagBilgiPaneli, BorderLayout.EAST);
        ustPanel.add(xpSatiri, BorderLayout.SOUTH);
        return ustPanel;
    }

    private JPanel gorevEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(12, 12));
        anaPanel.setBackground(arkaPlanRengi);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel ustKart = new JPanel(new BorderLayout(8, 8));
        ustKart.setBackground(Color.WHITE);
        ustKart.setBorder(kartCercevesi(12, 14));

        JLabel formBaslik = new JLabel("Yeni Görev Ekle");
        formBaslik.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        formBaslik.setForeground(new Color(30, 41, 59));

        JPanel eklemeFormu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        eklemeFormu.setOpaque(false);
        gorevAdiKutusu.setPreferredSize(new Dimension(230, 32));
        dakikaSecici.setPreferredSize(new Dimension(72, 32));
        saniyeSecici.setPreferredSize(new Dimension(65, 32));

        JButton ekleButonu = butonOlustur("+ Görev Ekle", new Color(37, 99, 235));
        ekleButonu.addActionListener(e -> {
            String gorevAdi = gorevAdiKutusu.getText().trim();
            int toplamSaniye = (int) dakikaSecici.getValue() * 60 + (int) saniyeSecici.getValue();

            if (gorevAdi.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lütfen bir görev adı giriniz!");
            } else if (toplamSaniye <= 0) {
                JOptionPane.showMessageDialog(this, "Lütfen 0'dan büyük bir süre giriniz!");
            } else {
                oyunMotoru.gorevEkle(gorevAdi, toplamSaniye);
                gorevAdiKutusu.setText("");
                ekraniYenile();
            }
        });
        gorevAdiKutusu.addActionListener(e -> ekleButonu.doClick());

        eklemeFormu.add(new JLabel("Görev Adı:")); eklemeFormu.add(gorevAdiKutusu);
        eklemeFormu.add(new JLabel("Dakika:")); eklemeFormu.add(dakikaSecici);
        eklemeFormu.add(new JLabel("Saniye:")); eklemeFormu.add(saniyeSecici);
        eklemeFormu.add(ekleButonu);

        ustKart.add(formBaslik, BorderLayout.NORTH);
        ustKart.add(eklemeFormu, BorderLayout.CENTER);

        JPanel listeKarti = new JPanel(new BorderLayout(8, 10));
        listeKarti.setBackground(Color.WHITE);
        listeKarti.setBorder(kartCercevesi(12, 14));

        JLabel listeBaslik = new JLabel("Yapılacak Görevler");
        listeBaslik.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        listeBaslik.setForeground(new Color(30, 41, 59));

        yapilacaklarPaneli.setLayout(new BoxLayout(yapilacaklarPaneli, BoxLayout.Y_AXIS));
        yapilacaklarPaneli.setBackground(Color.WHITE);

        JScrollPane kaydirmaAlani = new JScrollPane(yapilacaklarPaneli);
        kaydirmaAlani.setBorder(BorderFactory.createEmptyBorder());
        kaydirmaAlani.getViewport().setBackground(Color.WHITE);

        listeKarti.add(listeBaslik, BorderLayout.NORTH);
        listeKarti.add(kaydirmaAlani, BorderLayout.CENTER);

        anaPanel.add(ustKart, BorderLayout.NORTH);
        anaPanel.add(listeKarti, BorderLayout.CENTER);
        return anaPanel;
    }

    private JPanel seriEkrani() {
        JPanel disPanel = new JPanel(new BorderLayout());
        disPanel.setBackground(arkaPlanRengi);
        disPanel.setBorder(BorderFactory.createEmptyBorder(24, 45, 24, 45));

        JPanel merkezKart = new JPanel();
        merkezKart.setLayout(new BoxLayout(merkezKart, BoxLayout.Y_AXIS));
        merkezKart.setBackground(Color.WHITE);
        merkezKart.setBorder(kartCercevesi(32, 36));

        buyukSeriYazisi = etiketOlustur("0 Günlük Seri", 30, true, new Color(15, 23, 42));
        bugunOdakYazisi = etiketOlustur("Bugünkü Odaklanma: 0 / 60 dk", 16, true, new Color(51, 65, 85));
        dondurmaHakkiYazisi = etiketOlustur("❄️ Seri Dondurma Hakkı: 1", 15, true, new Color(2, 132, 199));

        odakCubugu.setMaximumSize(new Dimension(460, 30));
        odakCubugu.setPreferredSize(new Dimension(460, 30));
        odakCubugu.setStringPainted(true);
        odakCubugu.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
        cubukRenklendir(odakCubugu, new Color(251, 146, 60), new Color(226, 232, 240));

        merkezKart.add(etiketOlustur("🔥", 64, false, new Color(251, 146, 60)));
        merkezKart.add(Box.createVerticalStrut(6));
        merkezKart.add(buyukSeriYazisi);
        merkezKart.add(Box.createVerticalStrut(6));
        merkezKart.add(etiketOlustur("Günde toplam 60 dakika odaklanarak serini devam ettir!", 14, false, new Color(100, 116, 139)));
        merkezKart.add(Box.createVerticalStrut(30));
        merkezKart.add(bugunOdakYazisi);
        merkezKart.add(Box.createVerticalStrut(10));
        merkezKart.add(odakCubugu);
        merkezKart.add(Box.createVerticalStrut(28));
        merkezKart.add(dondurmaHakkiYazisi);

        disPanel.add(merkezKart, BorderLayout.CENTER);
        return disPanel;
    }

    private JPanel magazaEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(12, 12));
        anaPanel.setBackground(arkaPlanRengi);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel baslik = new JLabel("💠 Odak Kristali Mağazası");
        baslik.setFont(new Font(Font.DIALOG, Font.BOLD, 17));
        baslik.setForeground(new Color(15, 23, 42));
        anaPanel.add(baslik, BorderLayout.NORTH);

        JPanel urunListesiPaneli = new JPanel(new GridLayout(0, 2, 12, 12));
        urunListesiPaneli.setBackground(arkaPlanRengi);
        urunListesiPaneli.add(urunKarti("⚡ 2 Saat 2x XP", "2 saat boyunca 2 kat XP kazan", "2X_XP", "2X_XP", 250));
        urunListesiPaneli.add(urunKarti("💠 2 Saat 2x Odak Kristali", "2 saat boyunca 2 kat kristal kazan", "2X_KRISTAL", "2X_KRISTAL", 250));
        urunListesiPaneli.add(urunKarti("❄️ Seri Dondurma Hakkı", "Giriş yapılmayan günde seriyi korur", "SERI_DONDURMA", "SERI_DONDURMA", 250));
        urunListesiPaneli.add(urunKarti("🏅 Ünvan: Zaman Bükücü", "Profilinde özel ünvan olarak görünür", "UNVAN", "Zaman Bükücü", 1000));
        urunListesiPaneli.add(urunKarti("🏅 Ünvan: Kristal Ustası", "Profilinde özel ünvan olarak görünür", "UNVAN", "Kristal Ustası", 1500));

        JScrollPane kaydirma = new JScrollPane(urunListesiPaneli);
        kaydirma.setBorder(BorderFactory.createEmptyBorder());
        kaydirma.getViewport().setBackground(arkaPlanRengi);
        anaPanel.add(kaydirma, BorderLayout.CENTER);
        return anaPanel;
    }

    private JPanel urunKarti(String urunAdi, String aciklama, String tur, String deger, int fiyat) {
        JPanel urunKartPaneli = new JPanel(new BorderLayout(8, 8));
        urunKartPaneli.setBackground(Color.WHITE);
        urunKartPaneli.setBorder(kartCercevesi(14, 16));

        JLabel adEtiketi = new JLabel(urunAdi);
        adEtiketi.setFont(new Font(Font.DIALOG, Font.BOLD, 15));
        adEtiketi.setForeground(new Color(15, 23, 42));

        JLabel aciklamaEtiketi = new JLabel(aciklama);
        aciklamaEtiketi.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
        aciklamaEtiketi.setForeground(new Color(100, 116, 139));

        JButton satinAlButonu = butonOlustur("💠 " + fiyat + " Kristal - Satın Al", new Color(2, 132, 199));
        satinAlButonu.addActionListener(e -> {
            String sonuc = oyunMotoru.satinAl(tur, deger, fiyat);
            JOptionPane.showMessageDialog(this, "BASARILI".equals(sonuc) ? urunAdi + " satın alındı!" : sonuc);
            ekraniYenile();
        });

        urunKartPaneli.add(adEtiketi, BorderLayout.NORTH);
        urunKartPaneli.add(aciklamaEtiketi, BorderLayout.CENTER);
        urunKartPaneli.add(satinAlButonu, BorderLayout.SOUTH);
        return urunKartPaneli;
    }

    private JPanel hesapEkrani() {
        JPanel anaPanel = new JPanel(new BorderLayout(14, 14));
        anaPanel.setBackground(arkaPlanRengi);
        anaPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel profilPaneli = new JPanel(new BorderLayout(16, 12));
        profilPaneli.setBackground(Color.WHITE);
        profilPaneli.setBorder(kartCercevesi(14, 16));

        JLabel profilBaslik = new JLabel("Profil Ayarları");
        profilBaslik.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        profilBaslik.setForeground(new Color(30, 41, 59));

        JPanel bilgiFormu = new JPanel(new GridLayout(2, 2, 10, 8));
        bilgiFormu.setOpaque(false);
        kullaniciAdiKutusu.setPreferredSize(new Dimension(200, 30));
        unvanSecici.setPreferredSize(new Dimension(200, 30));
        bilgiFormu.add(new JLabel("Kullanıcı Adı:")); bilgiFormu.add(kullaniciAdiKutusu);
        bilgiFormu.add(new JLabel("Aktif Ünvan:")); bilgiFormu.add(unvanSecici);

        JButton kaydetButonu = butonOlustur("Değişiklikleri Kaydet", new Color(37, 99, 235));
        kaydetButonu.addActionListener(e -> {
            String yeniAd = kullaniciAdiKutusu.getText().trim().isEmpty() ? "Kullanıcı" : kullaniciAdiKutusu.getText().trim();
            oyunMotoru.profilGuncelle(yeniAd, (String) unvanSecici.getSelectedItem());
            ekraniYenile();
        });

        JPanel profilIcerik = new JPanel(new BorderLayout(16, 0));
        profilIcerik.setOpaque(false);
        profilIcerik.add(etiketOlustur("👤", 50, false, null), BorderLayout.WEST);
        profilIcerik.add(bilgiFormu, BorderLayout.CENTER);

        profilPaneli.add(profilBaslik, BorderLayout.NORTH);
        profilPaneli.add(profilIcerik, BorderLayout.CENTER);
        profilPaneli.add(kaydetButonu, BorderLayout.SOUTH);

        JPanel odakKarti = new JPanel(new BorderLayout(8, 10));
        odakKarti.setBackground(Color.WHITE);
        odakKarti.setBorder(kartCercevesi(14, 16));

        JLabel odakBaslik = new JLabel("Son 7 Günlük Odaklanma Süreleri");
        odakBaslik.setFont(new Font(Font.DIALOG, Font.BOLD, 14));
        odakBaslik.setForeground(new Color(30, 41, 59));

        haftalikOdakPaneli.setBackground(Color.WHITE);
        haftalikOdakPaneli.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));

        JScrollPane odakKaydirmaAlani = new JScrollPane(haftalikOdakPaneli);
        odakKaydirmaAlani.setBorder(BorderFactory.createEmptyBorder());
        odakKaydirmaAlani.getViewport().setBackground(Color.WHITE);

        odakKarti.add(odakBaslik, BorderLayout.NORTH);
        odakKarti.add(odakKaydirmaAlani, BorderLayout.CENTER);

        anaPanel.add(profilPaneli, BorderLayout.NORTH);
        anaPanel.add(odakKarti, BorderLayout.CENTER);
        return anaPanel;
    }

    private void ekraniYenile() {
        Kullanici kullanici = oyunMotoru.kullaniciGetir();
        int gerekenXp = oyunMotoru.gerekenXp(kullanici.getSeviye());

        kullaniciYazisi.setText("👤 " + kullanici.getAd() + "  •  " + kullanici.getUnvan());
        kristalYazisi.setText("💠 " + oyunMotoru.sayiYaz(kullanici.getKristal()) + " Odak Kristali");
        ustSeriYazisi.setText("🔥 " + kullanici.getSeri() + " Gün");
        guclendirmeYazisi.setText((kullanici.isIkiKatXp() ? "[⚡2x XP] " : "") + (kullanici.isIkiKatKristal() ? "[💠2x Kristal]" : ""));

        seviyeYazisi.setText("Seviye " + kullanici.getSeviye());
        xpCubugu.setMaximum(gerekenXp * 100);
        xpCubugu.setValue((int) Math.round(kullanici.getXp() * 100));
        xpCubugu.setString(oyunMotoru.sayiYaz(kullanici.getXp()) + " / " + gerekenXp + " XP");

        yapilacaklarPaneli.removeAll();
        ArrayList<Gorev> gorevler = oyunMotoru.gorevleriGetir();
        if (gorevler.isEmpty()) {
            JLabel bosEtiket = etiketOlustur("Henüz eklenmiş bir görev yok. Yukarıdan yeni bir görev ekleyerek başla!", 13, false, new Color(148, 163, 184));
            bosEtiket.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 10));
            yapilacaklarPaneli.add(bosEtiket);
        } else {
            for (Gorev gorev : gorevler) {
                int toplamSaniye = gorev.getToplamSaniye();
                JPanel gorevSatiri = new JPanel(new BorderLayout(10, 0));
                gorevSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
                gorevSatiri.setBackground(new Color(248, 250, 252));
                gorevSatiri.setBorder(kartCercevesi(8, 12));

                JLabel gorevBilgi = new JLabel(gorev.getBaslik() + "   •   " + (toplamSaniye / 60) + " dk " + (toplamSaniye % 60) + " sn");
                gorevBilgi.setFont(new Font(Font.DIALOG, Font.BOLD, 13));
                gorevBilgi.setForeground(new Color(30, 41, 59));

                JButton baslaButonu = butonOlustur("▶ Başla", new Color(22, 163, 74));
                baslaButonu.addActionListener(e -> sayacPenceresiAc(gorev));

                JButton silButonu = butonOlustur("Sil", new Color(220, 38, 38));
                silButonu.addActionListener(e -> { oyunMotoru.gorevSil(gorev.getId()); ekraniYenile(); });

                JPanel sagButonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
                sagButonlar.setOpaque(false);
                sagButonlar.add(baslaButonu);
                sagButonlar.add(silButonu);

                gorevSatiri.add(gorevBilgi, BorderLayout.CENTER);
                gorevSatiri.add(sagButonlar, BorderLayout.EAST);
                yapilacaklarPaneli.add(gorevSatiri);
                yapilacaklarPaneli.add(Box.createVerticalStrut(8));
            }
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

        haftalikOdakPaneli.removeAll();
        for (String[] gunSatiri : oyunMotoru.haftalikOdakGetir()) {
            JPanel gunPaneli = new JPanel(new BorderLayout(12, 0));
            gunPaneli.setBackground(Color.WHITE);

            JLabel tarihEtiketi = new JLabel(gunSatiri[0]);
            tarihEtiketi.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
            tarihEtiketi.setForeground(new Color(51, 65, 85));

            int dakikaDegeri = Integer.parseInt(gunSatiri[2]);
            JProgressBar gunCubugu = new JProgressBar(0, 180);
            gunCubugu.setPreferredSize(new Dimension(0, 24));
            gunCubugu.setValue(Math.min(180, dakikaDegeri));
            gunCubugu.setStringPainted(true);
            gunCubugu.setFont(new Font(Font.DIALOG, Font.BOLD, 12));
            gunCubugu.setString(gunSatiri[1]);
            cubukRenklendir(gunCubugu, new Color(96, 165, 250), new Color(226, 232, 240));

            gunPaneli.add(tarihEtiketi, BorderLayout.WEST);
            gunPaneli.add(gunCubugu, BorderLayout.CENTER);
            haftalikOdakPaneli.add(gunPaneli);
        }
        haftalikOdakPaneli.revalidate();
        haftalikOdakPaneli.repaint();
    }

    private void sayacPenceresiAc(Gorev gorev) {
        JDialog sayacPenceresi = new JDialog(this, "Odaklanma Sayacı", true);
        sayacPenceresi.setSize(430, 310);
        sayacPenceresi.setLocationRelativeTo(this);
        sayacPenceresi.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        sayacPenceresi.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                geriSayimSayaci.stop();
            }
        });

        JPanel icerik = new JPanel(new BorderLayout(12, 14));
        icerik.setBackground(koyuPanelRengi);
        icerik.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JPanel ustBaslikPaneli = new JPanel();
        ustBaslikPaneli.setLayout(new BoxLayout(ustBaslikPaneli, BoxLayout.Y_AXIS));
        ustBaslikPaneli.setOpaque(false);
        ustBaslikPaneli.add(etiketOlustur("ODAKLANMA MODU", 11, true, new Color(147, 197, 253)));
        ustBaslikPaneli.add(Box.createVerticalStrut(4));
        ustBaslikPaneli.add(etiketOlustur(gorev.getBaslik(), 18, true, Color.WHITE));

        JPanel zamanKarti = new JPanel();
        zamanKarti.setLayout(new BoxLayout(zamanKarti, BoxLayout.Y_AXIS));
        zamanKarti.setBackground(new Color(30, 41, 59));
        zamanKarti.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(pasifSekmeRengi, 1),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        int toplamSure = gorev.getToplamSaniye();
        kalanSaniye = toplamSure;

        JLabel sureYazisi = etiketOlustur(String.format("%02d:%02d", kalanSaniye / 60, kalanSaniye % 60), 54, true, new Color(56, 189, 248));
        sureYazisi.setFont(new Font(Font.MONOSPACED, Font.BOLD, 54));

        JProgressBar sayacCubugu = new JProgressBar(0, toplamSure);
        cubukRenklendir(sayacCubugu, new Color(56, 189, 248), koyuPanelRengi);
        sayacCubugu.setValue(toplamSure);
        sayacCubugu.setMaximumSize(new Dimension(320, 10));
        sayacCubugu.setPreferredSize(new Dimension(320, 10));

        JLabel durumYazisi = etiketOlustur("Sayaç çalışıyor...", 12, false, new Color(148, 163, 184));

        zamanKarti.add(sureYazisi);
        zamanKarti.add(Box.createVerticalStrut(10));
        zamanKarti.add(sayacCubugu);
        zamanKarti.add(Box.createVerticalStrut(10));
        zamanKarti.add(durumYazisi);

        geriSayimSayaci = new Timer(1000, e -> {
            kalanSaniye--;
            sureYazisi.setText(String.format("%02d:%02d", kalanSaniye / 60, kalanSaniye % 60));
            sayacCubugu.setValue(kalanSaniye);
            if (kalanSaniye <= 0) {
                geriSayimSayaci.stop();
                sayacPenceresi.dispose();
                String sonucMesaji = oyunMotoru.goreviTamamla(gorev.getId(), gorev.getToplamSaniye());
                ekraniYenile();
                JOptionPane.showMessageDialog(this, sonucMesaji, "Görev Tamamlandı!", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton duraklatButonu = butonOlustur("⏸ Duraklat", new Color(234, 179, 8));
        duraklatButonu.setForeground(Color.BLACK);
        duraklatButonu.addActionListener(e -> {
            if (geriSayimSayaci.isRunning()) {
                geriSayimSayaci.stop();
                duraklatButonu.setText("▶ Devam Et");
                durumYazisi.setText("Duraklatıldı");
                durumYazisi.setForeground(new Color(250, 204, 21));
            } else {
                geriSayimSayaci.start();
                duraklatButonu.setText("⏸ Duraklat");
                durumYazisi.setText("Sayaç çalışıyor...");
                durumYazisi.setForeground(new Color(148, 163, 184));
            }
        });

        JButton vazgecButonu = butonOlustur("Vazgeç", new Color(220, 38, 38));
        vazgecButonu.addActionListener(e -> { geriSayimSayaci.stop(); sayacPenceresi.dispose(); });

        JPanel kontrolPaneli = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        kontrolPaneli.setOpaque(false);
        kontrolPaneli.add(duraklatButonu);
        kontrolPaneli.add(vazgecButonu);

        icerik.add(ustBaslikPaneli, BorderLayout.NORTH);
        icerik.add(zamanKarti, BorderLayout.CENTER);
        icerik.add(kontrolPaneli, BorderLayout.SOUTH);
        sayacPenceresi.setContentPane(icerik);

        geriSayimSayaci.start();
        sayacPenceresi.setVisible(true);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new AnaUygulama().setVisible(true));
    }
}