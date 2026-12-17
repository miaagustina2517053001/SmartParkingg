package com.mycompany.smartparkingg.model;

/**
 * Exception bisnis (checked) yang dilempar saat kendaraan dengan plat tertentu
 * tidak ada di dalam sistem parkir.
 */
public class KendaraanTidakDitemukanException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param platNomor plat nomor yang dicari
     */
    public KendaraanTidakDitemukanException(String platNomor) {
        super("Kendaraan dengan plat nomor '" + platNomor + "' tidak ditemukan!");
    }
}
