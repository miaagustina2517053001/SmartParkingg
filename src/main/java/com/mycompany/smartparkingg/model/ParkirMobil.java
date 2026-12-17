package com.mycompany.smartparkingg.model;

/** Kendaraan roda empat. Dapat dicuci dan diperiksa. */
public class ParkirMobil extends Kendaraan implements DapatDicuci, DapatDiperiksa {
    private static final long serialVersionUID = 1L;

    public static final int PINTU_MINIMAL = 2;
    public static final int PINTU_MAKSIMAL = 6;
    private static final int TARIF_JAM_PERTAMA = 5000;
    private static final int TARIF_JAM_BERIKUTNYA = 3000;

    private final int jumlahPintu;

    /**
     * @throws InputTidakValidException jika data dasar tidak valid atau pintu di luar {@value #PINTU_MINIMAL}-{@value #PINTU_MAKSIMAL}
     */
    public ParkirMobil(String platNomor, String pemilik, int lamaParkir, int jumlahPintu)
            throws InputTidakValidException {
        super(platNomor, pemilik, lamaParkir);
        if (jumlahPintu < PINTU_MINIMAL || jumlahPintu > PINTU_MAKSIMAL) {
            throw new InputTidakValidException(
                    "Jumlah pintu mobil harus " + PINTU_MINIMAL + " - " + PINTU_MAKSIMAL + "!");
        }
        this.jumlahPintu = jumlahPintu;
    }

    public int getJumlahPintu() { return jumlahPintu; }

    @Override
    public String getJenis() { return JENIS_MOBIL; }

    /** Jam pertama Rp5.000, jam berikutnya Rp3.000/jam. */
    @Override
    public double hitungTarif(int jam) {
        return TARIF_JAM_PERTAMA + (normalisasiJam(jam) - 1) * TARIF_JAM_BERIKUTNYA;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | " + jumlahPintu + " pintu";
    }

    @Override
    public String infoAreaParkir() {
        return "Mobil diarahkan ke Zona A (lantai 1 dan 2).";
    }

    @Override
    public String cuciKendaraan() {
        return "Mobil " + getPlatNomor() + " dicuci: sabun, bilas, dan vakum interior.";
    }

    @Override
    public String periksaKendaraan() {
        return "Petugas memeriksa bagasi dan " + jumlahPintu + " pintu mobil " + getPlatNomor() + ".";
    }
}
