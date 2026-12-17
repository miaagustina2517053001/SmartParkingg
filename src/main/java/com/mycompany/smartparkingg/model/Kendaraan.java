package com.mycompany.smartparkingg.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Superclass abstrak seluruh kendaraan yang parkir. Menegakkan aturan validasi
 * domain (plat, pemilik, lama parkir) sehingga objek yang tidak valid tidak pernah terbentuk.
 */
public abstract class Kendaraan implements Serializable {
    private static final long serialVersionUID = 1L;

    // ===== Introduce Constant: menggantikan magic string / magic number =====
    public static final String JENIS_MOBIL = "Mobil";
    public static final String JENIS_MOTOR = "Motor";
    public static final String JENIS_TRUK = "Truk";

    public static final String POLA_PLAT = "^[A-Z]{1,2}\\s?\\d{1,4}\\s?[A-Z]{0,3}$";
    public static final String POLA_NAMA = "[A-Za-z .']+";
    public static final int PANJANG_MINIMAL_NAMA = 3;
    public static final int JAM_MINIMAL = 1;
    public static final int JAM_MAKSIMAL = 72;
    public static final int PANJANG_CATATAN_MAKSIMAL = 100;
    public static final double DISKON_MEMBER_PERSEN = 10.0;
    public static final String KEPERLUAN_DEFAULT = "Lainnya";

    private final String platNomor;
    private final String pemilik;
    private int lamaParkir; // dalam jam
    private LocalDate tanggalMasuk;
    private String keperluan;
    private String catatan;

    /**
     * @param platNomor  plat nomor, format Indonesia (otomatis menjadi huruf besar)
     * @param pemilik    nama pemilik, minimal {@value #PANJANG_MINIMAL_NAMA} karakter huruf
     * @param lamaParkir lama parkir dalam jam, {@value #JAM_MINIMAL} sampai {@value #JAM_MAKSIMAL}
     * @throws InputTidakValidException jika salah satu data melanggar aturan
     */
    public Kendaraan(String platNomor, String pemilik, int lamaParkir) throws InputTidakValidException {
        if (platNomor == null || platNomor.trim().isEmpty()) {
            throw new InputTidakValidException("Plat nomor tidak boleh kosong!");
        }
        String platBersih = platNomor.trim().toUpperCase();
        if (!platBersih.matches(POLA_PLAT)) {
            throw new InputTidakValidException("Format plat nomor tidak valid (contoh: BE 1234 AB)!");
        }
        if (pemilik == null || pemilik.trim().isEmpty()) {
            throw new InputTidakValidException("Nama pemilik tidak boleh kosong!");
        }
        String pemilikBersih = pemilik.trim();
        if (pemilikBersih.length() < PANJANG_MINIMAL_NAMA) {
            throw new InputTidakValidException("Nama pemilik minimal " + PANJANG_MINIMAL_NAMA + " karakter!");
        }
        if (!pemilikBersih.matches(POLA_NAMA)) {
            throw new InputTidakValidException("Nama pemilik hanya boleh berisi huruf!");
        }
        validasiLamaParkir(lamaParkir);
        this.platNomor = platBersih;
        this.pemilik = pemilikBersih;
        this.lamaParkir = lamaParkir;
        this.tanggalMasuk = LocalDate.now();
        this.keperluan = KEPERLUAN_DEFAULT;
        this.catatan = "";
    }

    private static void validasiLamaParkir(int jam) throws InputTidakValidException {
        if (jam < JAM_MINIMAL || jam > JAM_MAKSIMAL) {
            throw new InputTidakValidException(
                    "Lama parkir harus antara " + JAM_MINIMAL + " dan " + JAM_MAKSIMAL + " jam!");
        }
    }

    // ===== Getter & Setter (hanya yang memang perlu diubah setelah objek dibuat) =====
    public String getPlatNomor() { return platNomor; }
    public String getPemilik() { return pemilik; }
    public int getLamaParkir() { return lamaParkir; }
    public LocalDate getTanggalMasuk() { return tanggalMasuk; }
    public String getKeperluan() { return keperluan; }
    public String getCatatan() { return catatan; }

    /**
     * @throws InputTidakValidException jika di luar rentang yang diizinkan
     */
    public void setLamaParkir(int lamaParkir) throws InputTidakValidException {
        validasiLamaParkir(lamaParkir);
        this.lamaParkir = lamaParkir;
    }

    /**
     * @throws InputTidakValidException jika tanggal masuk di masa depan
     */
    public void setTanggalMasuk(LocalDate tanggalMasuk) throws InputTidakValidException {
        if (tanggalMasuk == null || tanggalMasuk.isAfter(LocalDate.now())) {
            throw new InputTidakValidException("Tanggal masuk tidak boleh kosong atau di masa depan!");
        }
        this.tanggalMasuk = tanggalMasuk;
    }

    public void setKeperluan(String keperluan) {
        this.keperluan = (keperluan == null || keperluan.isBlank()) ? KEPERLUAN_DEFAULT : keperluan.trim();
    }

    /**
     * @throws InputTidakValidException jika lebih dari {@value #PANJANG_CATATAN_MAKSIMAL} karakter
     */
    public void setCatatan(String catatan) throws InputTidakValidException {
        String bersih = (catatan == null) ? "" : catatan.trim();
        if (bersih.length() > PANJANG_CATATAN_MAKSIMAL) {
            throw new InputTidakValidException(
                    "Catatan maksimal " + PANJANG_CATATAN_MAKSIMAL + " karakter (sekarang " + bersih.length() + ")!");
        }
        this.catatan = bersih;
    }

    /** Parkir minimal dihitung 1 jam. */
    protected int normalisasiJam(int jam) {
        return Math.max(jam, JAM_MINIMAL);
    }

    // ===== Method yang di-override oleh setiap subclass =====
    /** @return nama jenis kendaraan (lihat konstanta JENIS_*) */
    public abstract String getJenis();

    /** @param jam lama parkir @return tarif normal dalam rupiah */
    public abstract double hitungTarif(int jam);

    /** @return penjelasan zona parkir untuk jenis kendaraan ini */
    public abstract String infoAreaParkir();

    // ===== Overloading hitungTarif =====
    /** Tarif normal berdasarkan lama parkir objek ini. */
    public double hitungTarif() {
        return hitungTarif(lamaParkir);
    }

    /** Tarif setelah dipotong diskon persen tertentu. */
    public double hitungTarif(int jam, double diskonPersen) {
        double tarif = hitungTarif(jam);
        return tarif - (tarif * diskonPersen / 100);
    }

    /** Tarif dengan diskon {@value #DISKON_MEMBER_PERSEN}% jika member. */
    public double hitungTarif(int jam, boolean member) {
        return member ? hitungTarif(jam, DISKON_MEMBER_PERSEN) : hitungTarif(jam);
    }

    /** @return ringkasan satu baris untuk ListView */
    public String getInfoTeks() {
        return String.format("%-6s | %-12s | %-8s | %2d jam | Rp%,.0f",
                getJenis(), platNomor, pemilik, lamaParkir, hitungTarif());
    }

    /** @return detail lengkap (banyak baris) untuk dialog */
    public String getDetailTeks() {
        return "Jenis          : " + getJenis()
                + "\nPlat Nomor     : " + platNomor
                + "\nPemilik        : " + pemilik
                + "\nLama Parkir    : " + lamaParkir + " jam"
                + "\nTanggal Masuk  : " + (tanggalMasuk == null ? "-" : tanggalMasuk.toString())
                + "\nKeperluan      : " + keperluan
                + "\nCatatan        : " + (catatan.isEmpty() ? "-" : catatan)
                + "\nTarif          : " + String.format("Rp%,.0f", hitungTarif())
                + "\n\nRingkasan: " + getInfoTeks();
    }
}
