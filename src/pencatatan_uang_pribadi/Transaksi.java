package pencatatan_uang_pribadi;

import java.util.Date; // Kita pakai java.util.Date

// Ini adalah POJO (Plain Old Java Object) / Bean
// Hanya berisi data dan getter/setter
public class Transaksi {
    private int id;
    private String deskripsi;
    private String tipe; // "Pemasukan" atau "Pengeluaran"
    private double jumlah;
    private Date tanggal;

    // Constructor untuk data DARI database
    public Transaksi(int id, String deskripsi, String tipe, double jumlah, Date tanggal) {
        this.id = id;
        this.deskripsi = deskripsi;
        this.tipe = tipe;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
    }

    // Constructor untuk data BARU (belum masuk DB, id & tanggal otomatis)
    public Transaksi(String deskripsi, String tipe, double jumlah) {
        this.deskripsi = deskripsi;
        this.tipe = tipe;
        this.jumlah = jumlah;
    }

    // --- Getter dan Setter ---
    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }

    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }

    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    
    @Override
    public String toString() {
        return "Deskripsi: " + deskripsi + " | Tipe: " + tipe + " | Jumlah: Rp" + jumlah;
    }
}