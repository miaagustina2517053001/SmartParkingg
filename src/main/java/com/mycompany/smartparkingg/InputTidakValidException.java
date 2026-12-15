package com.mycompany.smartparkingg;

// Custom Exception (checked): dilempar saat data kendaraan kosong / tidak valid
public class InputTidakValidException extends Exception {
    public InputTidakValidException(String pesan) {
        super(pesan);
    }
}