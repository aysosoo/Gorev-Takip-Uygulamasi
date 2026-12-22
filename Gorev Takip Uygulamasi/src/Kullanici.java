public class Kullanici {
    private String ad;
    private double xp;
    private int seviye;
    private double kristal;
    private int seri;
    private int dondurma;
    private String unvan;
    private boolean ikiKatXp;
    private boolean ikiKatKristal;

    public Kullanici(String ad, double xp, int seviye, double kristal, int seri, int dondurma, String unvan, boolean ikiKatXp, boolean ikiKatKristal) {
        this.ad = ad;
        this.xp = xp;
        this.seviye = seviye;
        this.kristal = kristal;
        this.seri = seri;
        this.dondurma = dondurma;
        this.unvan = unvan;
        this.ikiKatXp = ikiKatXp;
        this.ikiKatKristal = ikiKatKristal;
    }

    public String getAd() { return ad; }
    public double getXp() { return xp; }
    public int getSeviye() { return seviye; }
    public double getKristal() { return kristal; }
    public int getSeri() { return seri; }
    public int getDondurma() { return dondurma; }
    public String getUnvan() { return unvan; }
    public boolean isIkiKatXp() { return ikiKatXp; }
    public boolean isIkiKatKristal() { return ikiKatKristal; }
}