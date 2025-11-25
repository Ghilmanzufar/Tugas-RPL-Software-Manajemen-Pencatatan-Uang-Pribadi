package pencatatan_uang_pribadi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class KoneksiDatabase {
    // Info database Anda
    private static final String URL = "jdbc:mysql://localhost:3306/db_keuangan_pribadi";
    private static final String USER = "root"; // Sesuaikan jika user Anda berbeda
    private static final String PASSWORD = ""; // Sesuaikan jika Anda punya password

    // HAPUS 'private static Connection koneksi;' DARI SINI

    /**
     * Method ini sekarang berfungsi sebagai "factory".
     * Ia akan membuat dan mengembalikan KONEKSI BARU setiap kali dipanggil.
     */
    public static Connection getKoneksi() throws SQLException {
        
        // 1. Daftarkan Driver (opsional di JDBC modern, tapi baik untuk ada)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Ini akan menjadi SQLException, yang akan ditangkap oleh Controller
            throw new SQLException("Gagal menemukan Driver MySQL JDBC.", e);
        }
        
        // 2. Buat dan kembalikan koneksi BARU
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}