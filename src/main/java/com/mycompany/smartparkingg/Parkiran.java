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

public class Parkiran {
    public static final String FILE_DATA = "data_parkiran.dat";

    private String nama;

    private ZonaParkir zonaA;
    private ZonaParkir zonaB;
    private ZonaParkir zonaC;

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

    public void tambahMember(Member m) throws InputTidakValidException {
        if (dataMember.containsKey(m.getPlatNomor())) {
            throw new InputTidakValidException("Plat " + m.getPlatNomor() + " sudah terdaftar sebagai member!");
        }
        dataMember.put(m.getPlatNomor(), m);
    }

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

    public String getNama() { return nama; }
}