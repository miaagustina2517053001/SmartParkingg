package com.mycompany.smartparkingg;

// ASSOCIATION: class mandiri yang hanya berinteraksi lewat parameter method
public class TransaksiParkir {
    private static int counter = 0;
    private final int nomorTransaksi;

    public TransaksiParkir() {
        this.nomorTransaksi = ++counter;
    }

    // Non-member (overloading)
    public void prosesKeluar(Kendaraan k) throws InputTidakValidException {
        prosesKeluar(k, null);
    }

    // Parameter: objek utama (Kendaraan) + objek entitas pendukung (Member, boleh null)
    public void prosesKeluar(Kendaraan k, Member m) throws InputTidakValidException {
        if (k == null) {
            throw new InputTidakValidException("Kendaraan tidak boleh kosong!");
        }
        if (m != null && !m.getPlatNomor().equalsIgnoreCase(k.getPlatNomor())) {
            throw new InputTidakValidException("Member " + m.getNama() + " tidak terdaftar untuk plat " + k.getPlatNomor());
        }
        System.out.println("\n>>> TRANSAKSI PARKIR #" + String.format("%03d", nomorTransaksi) + " <<<");
        k.tampilkanInfo(); // dynamic binding
        System.out.println("--------------------------------------------");
        if (m != null) {
            System.out.println("Status Member  : MEMBER a.n. " + m.getNama());
            System.out.printf("Tarif Normal   : Rp%,.0f%n", k.hitungTarif());
            System.out.printf("Total Bayar    : Rp%,.0f (diskon member 10%%)%n",
                    k.hitungTarif(k.getLamaParkir(), true));
        } else {
            System.out.println("Status Member  : Non-member");
            System.out.printf("Total Bayar    : Rp%,.0f%n", k.hitungTarif());
        }
        System.out.println("Status Transaksi: LUNAS");
    }
}