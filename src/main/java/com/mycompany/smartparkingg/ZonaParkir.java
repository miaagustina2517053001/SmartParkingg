package com.mycompany.smartparkingg;


import java.io.Serializable;

public class ZonaParkir implements Serializable {
    private static final long serialVersionUID = 1L;

    private String nama;
    private String jenisKendaraan;
    private int kapasitas;

    public ZonaParkir(String nama, String jenisKendaraan, int kapasitas) {
        this.nama = nama;
        this.jenisKendaraan = jenisKendaraan;
        this.kapasitas = kapasitas;
    }

    public String getNama() { return nama; }
    public String getJenisKendaraan() { return jenisKendaraan; }
    public int getKapasitas() { return kapasitas; }

    public void bukaZona(int terisi) {
        System.out.printf("%-8s: untuk %-5s | terisi %d dari %d slot | sisa %d slot%n",
                nama, jenisKendaraan, terisi, kapasitas, (kapasitas - terisi));
    }
}