package com.mycompany.smartparkingg;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

// ASSOCIATION: class mandiri yang hanya berinteraksi lewat parameter method
public class TransaksiParkir {
    public static final String FILE_LOG = "log_transaksi.txt";
    private static int counter = 0;
    private final int nomorTransaksi;

    public TransaksiParkir() {
        this.nomorTransaksi = ++counter;
    }

    // Lanjutkan nomor transaksi dari log lama (jumlah baris = jumlah transaksi sebelumnya)
    public static void muatCounterDariLog() {
        File f = new File(FILE_LOG);
        if (!f.exists()) {
            return;
        }
        try {
            Scanner sc = new Scanner(f);
            int n = 0;
            while (sc.hasNextLine()) {
                if (!sc.nextLine().trim().isEmpty()) n++;
            }
            sc.close();
            counter = n;
        } catch (IOException e) {
            System.out.println("[FILE] Gagal membaca log lama: " + e.getMessage());
        }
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
        double total;
        System.out.println("\n>>> TRANSAKSI PARKIR #" + String.format("%03d", nomorTransaksi) + " <<<");
        k.tampilkanInfo(); // dynamic binding
        System.out.println("--------------------------------------------");
        if (m != null) {
            total = k.hitungTarif(k.getLamaParkir(), true);
            System.out.println("Status Member  : MEMBER a.n. " + m.getNama());
            System.out.printf("Tarif Normal   : Rp%,.0f%n", k.hitungTarif());
            System.out.printf("Total Bayar    : Rp%,.0f (diskon member 10%%)%n", total);
        } else {
            total = k.hitungTarif();
            System.out.println("Status Member  : Non-member");
            System.out.printf("Total Bayar    : Rp%,.0f%n", total);
        }
        System.out.println("Status Transaksi: LUNAS");
        catatLog(k, m, total);
    }

    // Versi String untuk GUI: mengembalikan struk sebagai teks (dan tetap mencatat log ke file)
    public String prosesKeluarTeks(Kendaraan k, Member m) throws InputTidakValidException {
        if (k == null) {
            throw new InputTidakValidException("Kendaraan tidak boleh kosong!");
        }
        if (m != null && !m.getPlatNomor().equalsIgnoreCase(k.getPlatNomor())) {
            throw new InputTidakValidException("Member " + m.getNama() + " tidak terdaftar untuk plat " + k.getPlatNomor());
        }
        StringBuilder sb = new StringBuilder();
        double total;
        sb.append(">>> TRANSAKSI PARKIR #").append(String.format("%03d", nomorTransaksi)).append(" <<<\n");
        sb.append(k.getInfoTeks()).append("\n");
        sb.append("--------------------------------------------\n");
        if (m != null) {
            total = k.hitungTarif(k.getLamaParkir(), true);
            sb.append("Status Member   : MEMBER a.n. ").append(m.getNama()).append("\n");
            sb.append(String.format("Tarif Normal    : Rp%,.0f%n", k.hitungTarif()));
            sb.append(String.format("Total Bayar     : Rp%,.0f (diskon member 10%%)%n", total));
        } else {
            total = k.hitungTarif();
            sb.append("Status Member   : Non-member\n");
            sb.append(String.format("Total Bayar     : Rp%,.0f%n", total));
        }
        sb.append("Status Transaksi: LUNAS\n");
        catatLog(k, m, total);
        sb.append("[FILE] Transaksi dicatat ke ").append(FILE_LOG);
        return sb.toString();
    }

    // FILE I/O TEKS (Write): FileWriter mode append (true) agar log lama tidak terhapus
    private void catatLog(Kendaraan k, Member m, double total) {
        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String status = (m != null) ? "MEMBER(" + m.getNama() + ")" : "NON-MEMBER";
        String baris = String.format("[%s] TRX#%03d | %s | %s | %s | Rp%,.0f | LUNAS",
                waktu, nomorTransaksi, k.getJenis(), k.getPlatNomor(), status, total);
        FileWriter pipaTulis = null;
        try {
            pipaTulis = new FileWriter(FILE_LOG, true);
            pipaTulis.write(baris + "\n");
            System.out.println("[FILE] Transaksi dicatat ke " + FILE_LOG);
        } catch (IOException e) {
            System.out.println("[FILE] Gagal menulis log: " + e.getMessage());
        } finally {
            try {
                if (pipaTulis != null) pipaTulis.close(); // wajib ditutup agar file tersimpan
            } catch (IOException e) {
                System.out.println("[FILE] Gagal menutup file log: " + e.getMessage());
            }
        }
    }
}