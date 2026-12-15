package com.mycompany.smartparkingg;

// ENTITAS PENDUKUNG (Aggregation): mandiri, dibuat di luar Parkiran
public class Member {
    private String platNomor;
    private String nama;

    public Member(String platNomor, String nama) {
        this.platNomor = platNomor.trim().toUpperCase();
        this.nama = nama;
    }

    public String getPlatNomor() { return platNomor; }
    public String getNama() { return nama; }
}