package com.mycompany.smartparkingg.model;

/** Kendaraan berat. Dapat diperiksa (penimbangan muatan). */
public class ParkirTruk extends Kendaraan implements DapatDiperiksa {
    private static final long serialVersionUID = 1L;

    public static final double TONASE_MAKSIMAL = 50.0;
    private static final int TARIF_JAM_PERTAMA = 10000;
    private static final int TARIF_JAM_BERIKUTNYA = 6000;
    private static final int BIAYA_PER_TON = 2000;

    private final double tonase;

    /**
     * @throws InputTidakValidException jika data dasar tidak valid atau tonase di luar 0 - {@value #TONASE_MAKSIMAL} ton
     */
    public ParkirTruk(String platNomor, String pemilik, int lamaParkir, double tonase)
            throws InputTidakValidException {
        super(platNomor, pemilik, lamaParkir);
        if (tonase <= 0 || tonase > TONASE_MAKSIMAL) {
            throw new InputTidakValidException(
                    "Tonase truk harus lebih dari 0 dan maksimal " + TONASE_MAKSIMAL + " ton!");
        }
        this.tonase = tonase;
    }

    public double getTonase() { return tonase; }

    @Override
    public String getJenis() { return JENIS_TRUK; }

    /** Jam pertama Rp10.000, berikutnya Rp6.000/jam, ditambah biaya tonase Rp2.000/ton. */
    @Override
    public double hitungTarif(int jam) {
        return TARIF_JAM_PERTAMA + (normalisasiJam(jam) - 1) * TARIF_JAM_BERIKUTNYA + (tonase * BIAYA_PER_TON);
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | " + tonase + " ton";
    }

    @Override
    public String infoAreaParkir() {
        return "Truk diarahkan ke Zona C (area khusus kendaraan berat).";
    }

    @Override
    public String periksaKendaraan() {
        return "Petugas menimbang muatan truk " + getPlatNomor() + " (" + tonase + " ton).";
    }
}
