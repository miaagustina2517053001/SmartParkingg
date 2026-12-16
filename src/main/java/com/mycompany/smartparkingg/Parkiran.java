package com.mycompany.smartparkingg;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

// CLASS INDUK PENGELOLA SISTEM
public class Parkiran {
    public static final String FILE_DATA = "data_parkiran.dat";

    private String nama;

    // COMPOSITION: zona dibuat (new) di dalam constructor, tidak bisa hidup tanpa Parkiran
    private ZonaParkir zonaA;
    private ZonaParkir zonaB;
    private ZonaParkir zonaC;

    // AGGREGATION: Kendaraan dan Member dibuat di luar, lalu dimasukkan lewat method
    private ArrayList<Kendaraan> daftarKendaraan;
    private HashMap<String, Member> dataMember;

    public Parkiran(String nama) {
        this.nama = nama;
        this.zonaA = new ZonaParkir("Zona A", "Mobil", 10);
        this.zonaB = new ZonaParkir("Zona B", "Motor", 20);
        this.zonaC = new ZonaParkir("Zona C", "Truk", 3);
        this.daftarKendaraan = new ArrayList<>();
        this.dataMember = new HashMap<>();
    }

    // ===== Composition: info komponen internal =====
    public void bukaParkiran() {
        System.out.println("\n=========== " + nama.toUpperCase() + " ===========");
        System.out.println("Komponen internal (Composition):");
        zonaA.bukaZona(hitungTerisi("Mobil"));
        zonaB.bukaZona(hitungTerisi("Motor"));
        zonaC.bukaZona(hitungTerisi("Truk"));
    }

    private int hitungTerisi(String jenis) {
        int n = 0;
        for (Kendaraan k : daftarKendaraan) {
            if (k.getJenis().equals(jenis)) n++;
        }
        return n;
    }

    // ===== Aggregation: kendaraan (ArrayList) =====
    public void tambahKendaraan(Kendaraan k) {
        daftarKendaraan.add(k);
    }

    public void lihatSemuaKendaraan() {
        if (daftarKendaraan.isEmpty()) {
            System.out.println("Belum ada kendaraan yang parkir.");
            return;
        }
        double total = 0;
        System.out.println("\n=========== DAFTAR KENDARAAN PARKIR ===========");
        for (int i = 0; i < daftarKendaraan.size(); i++) {
            System.out.println("Kendaraan ke-" + (i + 1));
            Kendaraan k = daftarKendaraan.get(i);
            k.tampilkanInfo();
            total += k.hitungTarif();
        }
        System.out.println("--------------------------------------------");
        System.out.println("Jumlah Kendaraan        : " + daftarKendaraan.size());
        System.out.printf("Total Pendapatan Parkir : Rp%,.0f%n", total);
    }

    public Kendaraan cariKendaraan(String plat) throws KendaraanTidakDitemukanException {
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(plat.trim())) {
                return k;
            }
        }
        throw new KendaraanTidakDitemukanException(plat);
    }

    public Kendaraan getKendaraan(int index) { return daftarKendaraan.get(index); }
    public int getJumlahKendaraan() { return daftarKendaraan.size(); }

    public void ringkasanDaftar() {
        System.out.println("\nNo  Jenis   Plat Nomor      Pemilik");
        for (int i = 0; i < daftarKendaraan.size(); i++) {
            Kendaraan k = daftarKendaraan.get(i);
            System.out.printf("%-3d %-7s %-15s %s%n", (i + 1), k.getJenis(), k.getPlatNomor(), k.getPemilik());
        }
    }

    // ===== Aggregation: member (HashMap, key = plat nomor) =====
    public void tambahMember(Member m) throws InputTidakValidException {
        if (dataMember.containsKey(m.getPlatNomor())) {
            throw new InputTidakValidException("Plat " + m.getPlatNomor() + " sudah terdaftar sebagai member!");
        }
        dataMember.put(m.getPlatNomor(), m);
    }

    // Mengembalikan null jika bukan member
    public Member cariMember(String plat) {
        String key = plat.trim().toUpperCase();
        if (dataMember.containsKey(key)) {
            return dataMember.get(key);
        }
        return null;
    }

    public void lihatSemuaMember() {
        if (dataMember.isEmpty()) {
            System.out.println("Belum ada member terdaftar.");
            return;
        }
        System.out.println("Jumlah member : " + dataMember.size());
        int no = 1;
        for (String plat : dataMember.keySet()) {
            System.out.printf("%d. %-15s : %s%n", no++, plat, dataMember.get(plat).getNama());
        }
    }

    // ===== OBJECT SERIALIZATION: simpan ArrayList & HashMap ke file biner (.dat) =====
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_DATA);
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            mesinPembeku.writeObject(daftarKendaraan);
            mesinPembeku.writeObject(dataMember);
            mesinPembeku.close();
            System.out.println("[FILE] Data disimpan ke " + FILE_DATA + " ("
                    + daftarKendaraan.size() + " kendaraan, " + dataMember.size() + " member).");
        } catch (IOException e) {
            System.out.println("[FILE] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // ===== OBJECT DESERIALIZATION: muat kembali data dari file biner (.dat) =====
    // Mengembalikan true jika berhasil dimuat
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File f = new File(FILE_DATA);
        if (!f.exists()) {
            System.out.println("[FILE] File " + FILE_DATA + " belum ada, memakai data awal.");
            return false;
        }
        try {
            FileInputStream fileMasuk = new FileInputStream(f);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            daftarKendaraan = (ArrayList<Kendaraan>) mesinPembangkit.readObject();
            dataMember = (HashMap<String, Member>) mesinPembangkit.readObject();
            mesinPembangkit.close();
            System.out.println("[FILE] Data dimuat dari " + FILE_DATA + " ("
                    + daftarKendaraan.size() + " kendaraan, " + dataMember.size() + " member).");
            return true;
        } catch (FileNotFoundException e) {
            System.out.println("[FILE] File tidak ditemukan: " + e.getMessage());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[FILE] Gagal memuat data: " + e.getMessage());
        }
        return false;
    }

    // ===== FILE I/O TEKS (Read): baca log_transaksi.txt dengan File + Scanner =====
    public void bacaLogTransaksi() {
        File f = new File(TransaksiParkir.FILE_LOG);
        try {
            Scanner mesinBaca = new Scanner(f);
            System.out.println("\n=========== LOG TRANSAKSI (" + TransaksiParkir.FILE_LOG + ") ===========");
            int baris = 0;
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
                baris++;
            }
            mesinBaca.close();
            System.out.println("-------- Total " + baris + " transaksi tercatat --------");
        } catch (FileNotFoundException e) {
            System.out.println("[FILE] Belum ada log transaksi (file " + TransaksiParkir.FILE_LOG + " belum dibuat).");
        }
    }

    // ===== Method pembantu untuk GUI JavaFX (mengembalikan String) =====
    public void isiDataAwal() {
        try {
            tambahKendaraan(new ParkirMobil("B 1234 ABC", "Budi", 3, 4));
            tambahKendaraan(new ParkirMotor("BE 5678 XY", "Siti", 2, 150));
            tambahKendaraan(new ParkirTruk("BE 9012 TR", "Joko", 5, 8.0));
            tambahKendaraan(new ParkirMobil("BE 3456 DE", "Rina", 1, 5));
            tambahKendaraan(new ParkirMotor("BE 7890 GH", "Andi", 4, 125));

            tambahMember(new Member("B 1234 ABC", "Budi"));
            tambahMember(new Member("BE 5678 XY", "Siti"));
            tambahMember(new Member("BE 3456 DE", "Rina"));
        } catch (InputTidakValidException e) {
            System.out.println("[ERROR] Gagal mengisi data awal: " + e.getMessage());
        }
    }

    public int getJumlahMember() { return dataMember.size(); }

    public String getSemuaKendaraanTeks() {
        if (daftarKendaraan.isEmpty()) {
            return "Belum ada kendaraan yang parkir.";
        }
        StringBuilder sb = new StringBuilder();
        double total = 0;
        for (int i = 0; i < daftarKendaraan.size(); i++) {
            Kendaraan k = daftarKendaraan.get(i);
            sb.append(i + 1).append(". ").append(k.getInfoTeks()).append("\n");
            total += k.hitungTarif();
        }
        sb.append("\nTotal pendapatan parkir: Rp").append(String.format("%,.0f", total));
        return sb.toString();
    }

    // Live search: cocokkan kata kunci dengan jenis, plat, atau pemilik
    public String cariKendaraanLiveTeks(String kataKunci) {
        String kunci = kataKunci.trim().toLowerCase();
        if (kunci.isEmpty()) {
            return getSemuaKendaraanTeks();
        }
        StringBuilder sb = new StringBuilder();
        int ditemukan = 0;
        for (Kendaraan k : daftarKendaraan) {
            if (k.getJenis().toLowerCase().contains(kunci)
                    || k.getPlatNomor().toLowerCase().contains(kunci)
                    || k.getPemilik().toLowerCase().contains(kunci)) {
                ditemukan++;
                sb.append(ditemukan).append(". ").append(k.getInfoTeks()).append("\n");
            }
        }
        if (ditemukan == 0) {
            return "Tidak ada kendaraan yang cocok dengan \"" + kataKunci + "\".";
        }
        return sb.toString();
    }

    public String getSemuaMemberTeks() {
        if (dataMember.isEmpty()) {
            return "Belum ada member terdaftar.";
        }
        StringBuilder sb = new StringBuilder("Jumlah member: " + dataMember.size() + "\n");
        int no = 1;
        for (String plat : dataMember.keySet()) {
            Member m = dataMember.get(plat);
            sb.append(no++).append(". ").append(plat).append(" : ")
              .append(m.getNama()).append(" | ").append(m.getEmail()).append("\n");
        }
        return sb.toString();
    }

    public String getInfoZonaTeks() {
        return "Komponen internal (Composition):\n"
                + zonaA.getInfoTeks(hitungTerisi("Mobil")) + "\n"
                + zonaB.getInfoTeks(hitungTerisi("Motor")) + "\n"
                + zonaC.getInfoTeks(hitungTerisi("Truk"));
    }

    // Membaca log_transaksi.txt dengan File + Scanner, hasilnya berupa String
    public String bacaLogTeks() {
        File f = new File(TransaksiParkir.FILE_LOG);
        try {
            Scanner mesinBaca = new Scanner(f);
            StringBuilder sb = new StringBuilder();
            int baris = 0;
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
                baris++;
            }
            mesinBaca.close();
            return sb.append("\nTotal ").append(baris).append(" transaksi tercatat.").toString();
        } catch (FileNotFoundException e) {
            return "Belum ada log transaksi (file " + TransaksiParkir.FILE_LOG + " belum dibuat).";
        }
    }

    // ===== Tambahan Pertemuan 14: helper validasi, hapus, dan daftar untuk GUI =====
    // Validasi aturan bisnis: cek duplikasi plat
    public boolean platSudahAda(String plat) {
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(plat.trim())) return true;
        }
        return false;
    }

    public int getKapasitas(String jenis) {
        if ("Mobil".equals(jenis)) return zonaA.getKapasitas();
        if ("Motor".equals(jenis)) return zonaB.getKapasitas();
        return zonaC.getKapasitas();
    }

    public int getJumlahTerisi(String jenis) {
        return hitungTerisi(jenis);
    }

    // Validasi aturan bisnis: zona penuh
    public boolean zonaPenuh(String jenis) {
        return hitungTerisi(jenis) >= getKapasitas(jenis);
    }

    public boolean hapusKendaraan(Kendaraan k) {
        return daftarKendaraan.remove(k);
    }

    // Daftar kendaraan (difilter kata kunci) untuk ListView
    public ArrayList<Kendaraan> cariKendaraanList(String kataKunci) {
        String kunci = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        ArrayList<Kendaraan> hasil = new ArrayList<>();
        for (Kendaraan k : daftarKendaraan) {
            if (kunci.isEmpty()
                    || k.getJenis().toLowerCase().contains(kunci)
                    || k.getPlatNomor().toLowerCase().contains(kunci)
                    || k.getPemilik().toLowerCase().contains(kunci)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public String getNama() { return nama; }
}