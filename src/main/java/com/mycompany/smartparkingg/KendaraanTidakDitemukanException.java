package com.mycompany.smartparkingg;

// Custom Exception (checked): dilempar saat kendaraan yang dicari tidak ada
public class KendaraanTidakDitemukanException extends Exception {
    public KendaraanTidakDitemukanException(String platNomor) {
        super("Kendaraan dengan plat nomor '" + platNomor + "' tidak ditemukan!");
    }
}