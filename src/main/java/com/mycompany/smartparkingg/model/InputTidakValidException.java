package com.mycompany.smartparkingg.model;

/**
 * Exception bisnis (checked) yang dilempar Model ketika data kendaraan, member,
 * atau transaksi melanggar aturan validasi.
 */
public class InputTidakValidException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * @param pesan penjelasan aturan yang dilanggar (aman ditampilkan ke pengguna)
     */
    public InputTidakValidException(String pesan) {
        super(pesan);
    }
}
