import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class VeritabaniBaglanti {
	private static final String URL = "jdbc:mysql://localhost:3306/gorev_takip_db?useUnicode=true&characterEncoding=UTF-8"; // buraya URL giriniz
    private static final String KULLANICI = ""; // buraya kullanici adi giriniz (orn: root)
    private static final String SIFRE = ""; // buraya sifre giriniz 	

    public static Connection baglan() throws SQLException {
        return DriverManager.getConnection(URL, KULLANICI, SIFRE);
    }
}