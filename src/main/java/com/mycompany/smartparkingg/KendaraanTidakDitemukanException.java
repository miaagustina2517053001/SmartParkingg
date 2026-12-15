package com.mycompany.smartparkingg;


public class KendaraanTidakDitemukanException extends Exception {
    public KendaraanTidakDitemukanException(String platNomor) {
        super("Kendaraan dengan plat nomor '" + platNomor + "' tidak ditemukan!");
    }
}