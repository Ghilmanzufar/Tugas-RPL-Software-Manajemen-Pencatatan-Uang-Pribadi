package pencatatan_uang_pribadi;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {
    
    // Method untuk mengambil SEMUA transaksi dari DB
    public List<Transaksi> getAllTransaksi() throws SQLException {
        List<Transaksi> daftarTransaksi = new ArrayList<>();
        String sql = "SELECT * FROM transaksi ORDER BY tanggal DESC";
        
        try (Connection conn = KoneksiDatabase.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Transaksi trx = new Transaksi(
                    rs.getInt("id"),
                    rs.getString("deskripsi"),
                    rs.getString("tipe"),
                    rs.getDouble("jumlah"),
                    rs.getTimestamp("tanggal") // Ambil sebagai Timestamp
                );
                daftarTransaksi.add(trx);
            }
        }
        return daftarTransaksi;
    }

    // Method untuk menambah transaksi BARU ke DB
    public boolean addTransaksi(Transaksi trx) throws SQLException {
        // Kita hanya butuh 3 kolom, id dan tanggal otomatis oleh DB
        String sql = "INSERT INTO transaksi (deskripsi, tipe, jumlah) VALUES (?, ?, ?)";
        
        try (Connection conn = KoneksiDatabase.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, trx.getDeskripsi());
            pstmt.setString(2, trx.getTipe());
            pstmt.setDouble(3, trx.getJumlah());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Method untuk menghitung saldo saat ini LANGSUNG dari DB
    public double getSaldo() throws SQLException {
        // Query ini menjumlahkan semua 'Pemasukan' dan mengurangi semua 'Pengeluaran'
        String sql = "SELECT SUM(CASE WHEN tipe = 'Pemasukan' THEN jumlah ELSE -jumlah END) AS saldo FROM transaksi";
        
        try (Connection conn = KoneksiDatabase.getKoneksi();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getDouble("saldo");
            }
        }
        return 0.0; // Jika tidak ada transaksi
    }
    
    // Method untuk MENGHAPUS transaksi berdasarkan ID
    public boolean deleteTransaksi(int id) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id = ?";
        
        try (Connection conn = KoneksiDatabase.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id); // Set ID yang mau dihapus
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }

    // Method untuk MENGUPDATE transaksi berdasarkan ID
    // (Kita asumsikan Tipe tidak bisa diubah)
    public boolean updateTransaksi(int id, String deskripsi, double jumlah) throws SQLException {
        String sql = "UPDATE transaksi SET deskripsi = ?, jumlah = ? WHERE id = ?";
        
        try (Connection conn = KoneksiDatabase.getKoneksi();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, deskripsi);
            pstmt.setDouble(2, jumlah);
            pstmt.setInt(3, id); // WHERE id = ?
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
}