package pencatatan_uang_pribadi;

import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;

public class KeuanganController {
    private List<Transaksi> historiSaatIni; // Untuk menyimpan daftar transaksi
    private AplikasiKeuanganUI view; // Referensi ke View
    private TransaksiDAO dao;      // Referensi ke Model

    public KeuanganController(AplikasiKeuanganUI view) {
        this.view = view;
        this.dao = new TransaksiDAO(); // Buat instance DAO
    }

    // Dipanggil saat aplikasi pertama kali dimuat
    public void initController() {
        view.setVisible(true); // Tampilkan UI
        refreshData(); // Muat data awal
    }

    // Method untuk me-refresh semua data di UI
    public void refreshData() {
        try {
           double saldo = dao.getSaldo();
            // --- MODIFIKASI DI SINI ---
            // 1. Simpan daftar ke variabel kelas
            this.historiSaatIni = dao.getAllTransaksi(); 

            // 2. Kirim daftar yang sama ke view
            view.updateSaldoLabel(saldo);
            view.updateTabelHistori(this.historiSaatIni); // Gunakan variabel yg sudah disimpan

        } catch (SQLException e) {
            view.showError("Gagal memuat data dari database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Dipanggil oleh tombol 'Tambah Pemasukan' di View
    public void tambahPemasukan() {
        try {
            String deskripsi = view.getDeskripsiInput();
            double jumlah = view.getJumlahInput(); // getJumlahInput akan menangani validasi

            // Validasi saldo
            if (jumlah <= 0) {
                 view.showError("Jumlah harus lebih dari 0.");
                 return;
            }

            // 1. Buat objek Model
            Transaksi trx = new Transaksi(deskripsi, "Pemasukan", jumlah);
            
            // 2. Simpan ke DB via DAO
            dao.addTransaksi(trx);
            
            // 3. Refresh seluruh data di UI
            refreshData();
            view.bersihkanInput();
            view.showMessage("Pemasukan berhasil dicatat!");

        } catch (NumberFormatException e) {
            view.showError("Jumlah harus berupa angka yang valid.");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage()); // Error dari getJumlahInput
        } catch (SQLException e) {
            view.showError("Gagal menyimpan ke database: " + e.getMessage());
        }
    }

    // Dipanggil oleh tombol 'Tambah Pengeluaran' di View
    public void tambahPengeluaran() {
        try {
            String deskripsi = view.getDeskripsiInput();
            double jumlah = view.getJumlahInput();

            // Validasi saldo
            if (jumlah <= 0) {
                 view.showError("Jumlah harus lebih dari 0.");
                 return;
            }
            
            // Cek saldo cukup atau tidak
            double saldoSekarang = dao.getSaldo(); // Cek saldo terbaru
            if (jumlah > saldoSekarang) {
                view.showError("Saldo tidak mencukupi untuk pengeluaran ini.");
                return;
            }
            
            // 1. Buat objek Model
            Transaksi trx = new Transaksi(deskripsi, "Pengeluaran", jumlah);
            
            // 2. Simpan ke DB via DAO
            dao.addTransaksi(trx);
            
            // 3. Refresh seluruh data di UI
            refreshData();
            view.bersihkanInput();
            view.showMessage("Pengeluaran berhasil dicatat!");

        } catch (NumberFormatException e) {
            view.showError("Jumlah harus berupa angka yang valid.");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage()); // Error dari getJumlahInput
        } catch (SQLException e) {
            view.showError("Gagal menyimpan ke database: " + e.getMessage());
        }
    }
    
    // Dipanggil oleh tombol 'Hapus Pilihan' di View
    public void hapusTransaksi() {
        try {
            // 1. Tanya View, baris mana yang dipilih?
            int selectedIndex = view.getSelectedRowIndex();

            if (selectedIndex == -1) {
                view.showError("Silakan pilih transaksi di tabel yang ingin dihapus.");
                return;
            }

            // 2. Ambil ID Transaksi dari daftar yang kita simpan
            // Indeks tabel = indeks di List
            Transaksi trxToDelete = this.historiSaatIni.get(selectedIndex);
            int id = trxToDelete.getId();

            // 3. Konfirmasi
            int Pilihan = JOptionPane.showConfirmDialog(null, 
                "Anda yakin ingin menghapus transaksi:\n" + trxToDelete.getDeskripsi() + "?", 
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION);

            if (Pilihan == JOptionPane.YES_OPTION) {
                // 4. Perintahkan DAO untuk hapus
                dao.deleteTransaksi(id);

                // 5. Refresh data dan tampilkan pesan
                refreshData();
                view.showMessage("Transaksi berhasil dihapus.");
            }

        } catch (SQLException e) {
            view.showError("Gagal menghapus data: " + e.getMessage());
        }
    }
    
    // Dipanggil oleh tombol 'Edit Pilihan' di View
    public void editTransaksi() {
        try {
            // 1. Tanya View, baris mana yang dipilih?
            int selectedIndex = view.getSelectedRowIndex();

            if (selectedIndex == -1) {
                view.showError("Silakan pilih transaksi di tabel yang ingin diedit.");
                return;
            }

            // 2. Ambil Transaksi yang akan diedit
            Transaksi trxToEdit = this.historiSaatIni.get(selectedIndex);
            int id = trxToEdit.getId();

            // 3. Minta input baru ke pengguna (memunculkan nilai lama)
            String deskripsiBaru = JOptionPane.showInputDialog(
                null, 
                "Masukkan deskripsi baru:", 
                "Edit Transaksi", 
                JOptionPane.PLAIN_MESSAGE, 
                null, 
                null, 
                trxToEdit.getDeskripsi() // Nilai awal
            ).toString();

            String jumlahBaruStr = JOptionPane.showInputDialog(
                null, 
                "Masukkan jumlah baru:", 
                "Edit Transaksi", 
                JOptionPane.PLAIN_MESSAGE, 
                null, 
                null, 
                trxToEdit.getJumlah() // Nilai awal
            ).toString();

            // 4. Validasi input
            if (deskripsiBaru.isEmpty() || jumlahBaruStr.isEmpty()) {
                view.showError("Deskripsi dan Jumlah tidak boleh kosong.");
                return;
            }

            double jumlahBaru = Double.parseDouble(jumlahBaruStr); // Bisa error, perlu try-catch
            if (jumlahBaru <= 0) {
                 view.showError("Jumlah harus lebih dari 0.");
                 return;
            }

            // 5. Perintahkan DAO untuk update
            dao.updateTransaksi(id, deskripsiBaru, jumlahBaru);

            // 6. Refresh data
            refreshData();
            view.showMessage("Transaksi berhasil diperbarui.");

        } catch (NumberFormatException e) {
            view.showError("Jumlah baru harus berupa angka yang valid.");
        } catch (NullPointerException e) {
            // Pengguna menekan 'Cancel' di dialog
        } catch (SQLException e) {
            view.showError("Gagal mengupdate data: " + e.getMessage());
        }
    }
}