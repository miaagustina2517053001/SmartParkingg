package com.mycompany.smartparkingg;

// ENTITAS PENDUKUNG (Aggregation): mandiri, dibuat di luar Parkiran
import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String platNomor;
    private String nama;
    private String email; // Pertemuan 14: untuk validasi Regex (null pada data lama)

    public Member(String platNomor, String nama) {
        this(platNomor, nama, null);
    }

    public Member(String platNomor, String nama, String email) {
        this.platNomor = platNomor.trim().toUpperCase();
        this.nama = nama;
        this.email = email;
    }

    public String getPlatNomor() { return platNomor; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null || email.isEmpty()) ? "-" : email; }
}