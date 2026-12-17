package com.mycompany.smartparkingg.model;

import java.io.Serializable;

/**
 * Entitas pendukung (Aggregation): member parkir yang mendapat diskon.
 * Seluruh aturan validasi ditegakkan di konstruktor (Single Source of Truth).
 */
public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    public static final int PANJANG_MINIMAL_NAMA = 3;

    private final String platNomor;
    private final String nama;
    private final String email; // boleh null untuk member yang didaftarkan cepat

    /**
     * Membuat member tanpa email.
     *
     * @throws InputTidakValidException jika plat atau nama tidak memenuhi aturan
     */
    public Member(String platNomor, String nama) throws InputTidakValidException {
        this(platNomor, nama, null);
    }

    /**
     * @param platNomor plat nomor (otomatis diubah menjadi huruf besar)
     * @param nama      nama lengkap, minimal {@value #PANJANG_MINIMAL_NAMA} karakter
     * @param email     alamat email (opsional, jika diisi harus berformat valid)
     * @throws InputTidakValidException jika salah satu data melanggar aturan
     */
    public Member(String platNomor, String nama, String email) throws InputTidakValidException {
        if (platNomor == null || !platNomor.trim().toUpperCase().matches(Kendaraan.POLA_PLAT)) {
            throw new InputTidakValidException("Format plat member tidak valid (contoh: BE 1234 AB)!");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new InputTidakValidException("Nama member minimal " + PANJANG_MINIMAL_NAMA + " karakter!");
        }
        if (email != null && !email.trim().isEmpty() && !email.trim().matches(POLA_EMAIL)) {
            throw new InputTidakValidException("Format email tidak valid (contoh: nama@unila.ac.id)!");
        }
        this.platNomor = platNomor.trim().toUpperCase();
        this.nama = nama.trim();
        this.email = (email == null || email.trim().isEmpty()) ? null : email.trim();
    }

    public String getPlatNomor() { return platNomor; }
    public String getNama() { return nama; }

    /** @return email member, atau "-" jika tidak diisi */
    public String getEmail() { return (email == null) ? "-" : email; }

    /** @return ringkasan satu baris untuk ditampilkan di daftar */
    public String getInfoTeks() {
        return String.format("%-12s | %-15s | %s", platNomor, nama, getEmail());
    }
}
