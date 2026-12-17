package com.mycompany.smartparkingg.model;

import java.io.Serializable;

/**
 * Komponen (Composition) yang merepresentasikan satu zona parkir.
 * Objek ini hanya dibuat di dalam {@link Parkiran} dan tidak berdiri sendiri.
 */
public class ZonaParkir implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nama;
    private final String jenisKendaraan;
    private final int kapasitas;

    /**
     * @param nama           nama zona, misalnya "Zona A"
     * @param jenisKendaraan jenis kendaraan yang dilayani zona ini
     * @param kapasitas      jumlah slot parkir
     */
    public ZonaParkir(String nama, String jenisKendaraan, int kapasitas) {
        this.nama = nama;
        this.jenisKendaraan = jenisKendaraan;
        this.kapasitas = kapasitas;
    }

    public String getNama() { return nama; }
    public String getJenisKendaraan() { return jenisKendaraan; }
    public int getKapasitas() { return kapasitas; }

    /**
     * @param terisi jumlah slot yang sedang terpakai
     * @return sisa slot kosong
     */
    public int getSisa(int terisi) {
        return kapasitas - terisi;
    }
}
