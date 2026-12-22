public class Gorev {
    private int id;
    private String baslik;
    private int toplamSaniye;

    public Gorev(int id, String baslik, int toplamSaniye) {
        this.id = id;
        this.baslik = baslik;
        this.toplamSaniye = toplamSaniye;
    }

    public int getId() { return id; }
    public String getBaslik() { return baslik; }
    public int getToplamSaniye() { return toplamSaniye; }
}