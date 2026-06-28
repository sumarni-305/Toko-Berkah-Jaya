import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Koneksi {
    private static Connection koneksi;

    public static Connection getKoneksi() {
        try {
            // Menggunakan database baru temanmu yang sinkron
            String url = "jdbc:mysql://localhost:3306/berkah_jaya_db";
            String user = "root";
            String pass = "";
            
            // Daftarkan driver baru
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Buat koneksi segar agar tidak terkena "Connection Closed"
            koneksi = DriverManager.getConnection(url, user, pass);
            
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Driver MySQL tidak ditemukan: " + e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Koneksi ke database gagal: " + e.getMessage());
        }
        return koneksi;
    }
}