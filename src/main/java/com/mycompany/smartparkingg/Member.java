package com.mycompany.smartparkingg;

// ENTITAS PENDUKUNG (Aggregation): mandiri, dibuat di luar Parkiran
import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private String platNomor;
    private String nama;

    public Member(String platNomor, String nama) {
        this.platNomor = platNomor.trim().toUpperCase();
        this.nama = nama;
    }

    public String getPlatNomor() { return platNomor; }
    public String getNama() { return nama; }
}