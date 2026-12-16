package com.mycompany.smartparkingg;

import java.io.Serializable;
import java.time.LocalDate;

// Serializable ada di superclass, sehingga ParkirMobil/Motor/Truk otomatis ikut bisa disimpan
public abstract class Kendaraan implements Serializable {
    private static final long serialVersionUID = 1L;

    private String platNomor;
    private String pemilik;
    private int lamaParkir; // dalam jam

    // Metadata form Pertemuan 14 (objek lama dari file .dat bernilai null -> ditangani getter)
    private LocalDate tanggalMasuk;
    private String keperluan;
    private String catatan;

    // 'throws' + 'throw': validasi data saat objek dibuat
    public Kendaraan(String platNomor, String pemilik, int lamaParkir) throws InputTidakValidException {
        if (platNomor == null || platNomor.trim().isEmpty()) {
            throw new InputTidakValidException("Plat nomor tidak boleh kosong!");
        }
        if (pemilik == null || pemilik.trim().isEmpty()) {
            throw new InputTidakValidException("Nama pemilik tidak boleh kosong!");
        }
        if (lamaParkir < 1) {
            throw new InputTidakValidException("Lama parkir minimal 1 jam!");
        }
        this.platNomor = platNomor;
        this.pemilik = pemilik;
        this.lamaParkir = lamaParkir;
        this.tanggalMasuk = LocalDate.now();
        this.keperluan = "Lainnya";
        this.catatan = "";
    }

    // Getter & Setter
    public String getPlatNomor() { return platNomor; }
    public void setPlatNomor(String platNomor) { this.platNomor = platNomor; }
    public String getPemilik() { return pemilik; }
    public void setPemilik(String pemilik) { this.pemilik = pemilik; }
    public int getLamaParkir() { return lamaParkir; }
    public void setLamaParkir(int lamaParkir) { this.lamaParkir = lamaParkir; }

    // Getter & Setter metadata form (Pertemuan 14)
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public void setTanggalMasuk(LocalDate tanggalMasuk) { this.tanggalMasuk = tanggalMasuk; }
    public String getKeperluan() { return (keperluan == null) ? "-" : keperluan; }
    public void setKeperluan(String keperluan) { this.keperluan = keperluan; }
    public String getCatatan() { return (catatan == null) ? "" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    // Parkir minimal dihitung 1 jam
    protected int normalisasiJam(int jam) {
        return (jam < 1) ? 1 : jam;
    }

    // Method yang di-override oleh setiap subclass
    public abstract String getJenis();
    public abstract double hitungTarif(int jam);
    public abstract void infoAreaParkir();

    // 1. Tanpa parameter: pakai lama parkir objek
    public double hitungTarif() {
        return hitungTarif(lamaParkir);
    }

    // 2. Parameter jam + diskon (persen)
    public double hitungTarif(int jam, double diskonPersen) {
        double tarif = hitungTarif(jam);
        return tarif - (tarif * diskonPersen / 100);
    }

    // 3. Parameter jam + status member (diskon 10%)
    public double hitungTarif(int jam, boolean member) {
        return member ? hitungTarif(jam, 10.0) : hitungTarif(jam);
    }

    // Versi String dari info kendaraan (untuk ditampilkan di TextArea JavaFX)
    public String getInfoTeks() {
        return String.format("%-6s | %-12s | %-8s | %2d jam | Rp%,.0f",
                getJenis(), platNomor, pemilik, lamaParkir, hitungTarif());
    }

    // Detail lengkap untuk Alert (double-click pada daftar)
    public String getDetailTeks() {
        return "Jenis          : " + getJenis()
                + "\nPlat Nomor     : " + platNomor
                + "\nPemilik        : " + pemilik
                + "\nLama Parkir    : " + lamaParkir + " jam"
                + "\nTanggal Masuk  : " + (tanggalMasuk == null ? "-" : tanggalMasuk.toString())
                + "\nKeperluan      : " + getKeperluan()
                + "\nCatatan        : " + (getCatatan().isEmpty() ? "-" : getCatatan())
                + "\nTarif          : " + String.format("Rp%,.0f", hitungTarif())
                + "\n\nRingkasan: " + getInfoTeks();
    }

    // Method yang di-override untuk menampilkan informasi
    public void tampilkanInfo() {
        System.out.println("--------------------------------------------");
        System.out.printf("%-14s: %s%n", "Jenis", getJenis());
        System.out.printf("%-14s: %s%n", "Plat Nomor", platNomor);
        System.out.printf("%-14s: %s%n", "Pemilik", pemilik);
        System.out.printf("%-14s: %d jam%n", "Lama Parkir", lamaParkir);
    }
}