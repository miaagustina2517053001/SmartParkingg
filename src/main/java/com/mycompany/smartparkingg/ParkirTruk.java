package com.mycompany.smartparkingg;

public class ParkirTruk extends Kendaraan implements DapatDiperiksa {
    private double tonase;

    public ParkirTruk(String platNomor, String pemilik, int lamaParkir, double tonase)
            throws InputTidakValidException {
        super(platNomor, pemilik, lamaParkir);
        if (tonase <= 0) {
            throw new InputTidakValidException("Tonase truk harus lebih dari 0!");
        }
        this.tonase = tonase;
    }

    public double getTonase() { return tonase; }

    @Override
    public String getJenis() {
        return "Truk";
    }

    @Override
    public double hitungTarif(int jam) {
        int j = normalisasiJam(jam);
        return 10000 + (j - 1) * 6000 + (tonase * 2000);
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.printf("%-14s: %.1f ton%n", "Tonase", tonase);
        System.out.printf("%-14s: Rp%,.0f%n", "Tarif", hitungTarif());
    }

    @Override
    public void infoAreaParkir() {
        System.out.println("-> [AREA PARKIR] Truk diarahkan ke Zona C (area khusus kendaraan berat).");
    }

    @Override
    public void periksaKendaraan() {
        System.out.println("-> [PERIKSA] Petugas menimbang muatan truk " + getPlatNomor() + " (" + tonase + " ton).");
    }
}