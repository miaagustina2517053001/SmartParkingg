package com.mycompany.smartparkingg;

import java.util.ArrayList;
import java.util.HashMap;

// CLASS INDUK PENGELOLA SISTEM
public class Parkiran {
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

    public String getNama() { return nama; }
}