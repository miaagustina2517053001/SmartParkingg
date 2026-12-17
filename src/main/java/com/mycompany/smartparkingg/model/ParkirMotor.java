package com.mycompany.smartparkingg.model;

/** Kendaraan roda dua. Dapat dicuci. */
public class ParkirMotor extends Kendaraan implements DapatDicuci {
    private static final long serialVersionUID = 1L;

    public static final int CC_MINIMAL = 50;
    public static final int CC_MAKSIMAL = 2000;
    private static final int TARIF_JAM_PERTAMA = 2000;
    private static final int TARIF_JAM_BERIKUTNYA = 1000;

    private final int kapasitasCC;

    /**
     * @throws InputTidakValidException jika data dasar tidak valid atau cc di luar {@value #CC_MINIMAL}-{@value #CC_MAKSIMAL}
     */
    public ParkirMotor(String platNomor, String pemilik, int lamaParkir, int kapasitasCC)
            throws InputTidakValidException {
        super(platNomor, pemilik, lamaParkir);
        if (kapasitasCC < CC_MINIMAL || kapasitasCC > CC_MAKSIMAL) {
            throw new InputTidakValidException(
                    "Kapasitas mesin motor harus " + CC_MINIMAL + " - " + CC_MAKSIMAL + " cc!");
        }
        this.kapasitasCC = kapasitasCC;
    }

    public int getKapasitasCC() { return kapasitasCC; }

    @Override
    public String getJenis() { return JENIS_MOTOR; }

    /** Jam pertama Rp2.000, jam berikutnya Rp1.000/jam. */
    @Override
    public double hitungTarif(int jam) {
        return TARIF_JAM_PERTAMA + (normalisasiJam(jam) - 1) * TARIF_JAM_BERIKUTNYA;
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + " | " + kapasitasCC + " cc";
    }

    @Override
    public String infoAreaParkir() {
        return "Motor diarahkan ke Zona B (area roda dua).";
    }

    @Override
    public String cuciKendaraan() {
        return "Motor " + getPlatNomor() + " dicuci: semprot air dan lap bodi.";
    }
}
