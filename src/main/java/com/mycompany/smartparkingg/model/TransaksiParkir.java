package com.mycompany.smartparkingg.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Representasi satu transaksi keluar (Association: Kendaraan + Member).
 * Kelas ini murni menghitung dan menyusun teks; penulisan log dilakukan oleh {@link Parkiran}.
 */
public class TransaksiParkir {
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final String GARIS = "--------------------------------------------";

    private final int nomorTransaksi;
    private final Kendaraan kendaraan;
    private final Member member; // null jika non-member
    private final double totalBayar;

    /**
     * @param nomorTransaksi nomor urut transaksi
     * @param kendaraan      kendaraan yang keluar (wajib)
     * @param member         member pemilik plat tersebut, atau null jika bukan member
     * @throws InputTidakValidException jika kendaraan kosong atau member tidak cocok dengan plat
     */
    public TransaksiParkir(int nomorTransaksi, Kendaraan kendaraan, Member member) throws InputTidakValidException {
        if (kendaraan == null) {
            throw new InputTidakValidException("Kendaraan tidak boleh kosong!");
        }
        if (member != null && !member.getPlatNomor().equalsIgnoreCase(kendaraan.getPlatNomor())) {
            throw new InputTidakValidException(
                    "Member " + member.getNama() + " tidak terdaftar untuk plat " + kendaraan.getPlatNomor());
        }
        this.nomorTransaksi = nomorTransaksi;
        this.kendaraan = kendaraan;
        this.member = member;
        this.totalBayar = kendaraan.hitungTarif(kendaraan.getLamaParkir(), member != null);
    }

    public int getNomorTransaksi() { return nomorTransaksi; }
    public double getTotalBayar() { return totalBayar; }

    /** @return struk lengkap untuk ditampilkan ke pengguna */
    public String getStruk() {
        StringBuilder sb = new StringBuilder();
        sb.append(">>> TRANSAKSI PARKIR #").append(String.format("%03d", nomorTransaksi)).append(" <<<\n");
        sb.append(kendaraan.getInfoTeks()).append("\n").append(GARIS).append("\n");
        if (member != null) {
            sb.append("Status Member   : MEMBER a.n. ").append(member.getNama()).append("\n");
            sb.append(String.format("Tarif Normal    : Rp%,.0f\n", kendaraan.hitungTarif()));
            sb.append(String.format("Total Bayar     : Rp%,.0f (diskon member %.0f%%)\n",
                    totalBayar, Kendaraan.DISKON_MEMBER_PERSEN));
        } else {
            sb.append("Status Member   : Non-member\n");
            sb.append(String.format("Total Bayar     : Rp%,.0f\n", totalBayar));
        }
        sb.append("Status Transaksi: LUNAS");
        return sb.toString();
    }

    /** @return satu baris log untuk ditulis ke berkas teks */
    public String getBarisLog(LocalDateTime waktu) {
        String status = (member != null) ? "MEMBER(" + member.getNama() + ")" : "NON-MEMBER";
        return String.format("[%s] TRX#%03d | %s | %s | %s | Rp%,.0f | LUNAS",
                waktu.format(FORMAT_WAKTU), nomorTransaksi, kendaraan.getJenis(),
                kendaraan.getPlatNomor(), status, totalBayar);
    }
}
