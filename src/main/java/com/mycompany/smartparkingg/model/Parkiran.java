package com.mycompany.smartparkingg.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository / Manager Model: satu-satunya sumber kebenaran (Single Source of Truth)
 * untuk data kendaraan, member, zona parkir, dan transaksi. File I/O (.dat dan .txt)
 * berperan sebagai pengganti database. Kelas ini 100% bebas dari JavaFX.
 *
 * @author SmartParking Kampus
 * @version 2.0
 */
public class Parkiran {
    public static final String DEFAULT_FILE_DATA = "data_parkiran.dat";
    public static final String DEFAULT_FILE_LOG = "log_transaksi.txt";

    private static final int KAPASITAS_MOBIL = 10;
    private static final int KAPASITAS_MOTOR = 20;
    private static final int KAPASITAS_TRUK = 3;

    private final String nama;
    private final String fileData;
    private final String fileLog;

    // COMPOSITION: zona dibuat di dalam konstruktor, tidak bisa hidup tanpa Parkiran
    private final Map<String, ZonaParkir> zona = new LinkedHashMap<>();

    // AGGREGATION: Kendaraan dan Member dibuat di luar, lalu dimasukkan lewat method
    private ArrayList<Kendaraan> daftarKendaraan = new ArrayList<>();
    private HashMap<String, Member> dataMember = new HashMap<>();

    /** Membuat parkiran dengan berkas penyimpanan bawaan. */
    public Parkiran(String nama) {
        this(nama, DEFAULT_FILE_DATA, DEFAULT_FILE_LOG);
    }

    /**
     * Konstruktor dengan jalur berkas khusus, berguna agar pengujian tidak menimpa data asli.
     *
     * @param nama     nama parkiran
     * @param fileData jalur berkas serialisasi (.dat)
     * @param fileLog  jalur berkas log transaksi (.txt)
     */
    public Parkiran(String nama, String fileData, String fileLog) {
        this.nama = nama;
        this.fileData = fileData;
        this.fileLog = fileLog;
        zona.put(Kendaraan.JENIS_MOBIL, new ZonaParkir("Zona A", Kendaraan.JENIS_MOBIL, KAPASITAS_MOBIL));
        zona.put(Kendaraan.JENIS_MOTOR, new ZonaParkir("Zona B", Kendaraan.JENIS_MOTOR, KAPASITAS_MOTOR));
        zona.put(Kendaraan.JENIS_TRUK, new ZonaParkir("Zona C", Kendaraan.JENIS_TRUK, KAPASITAS_TRUK));
    }

    public String getNama() { return nama; }
    public String getFileData() { return fileData; }
    public String getFileLog() { return fileLog; }

    // ================= KENDARAAN =================

    /**
     * Menambahkan kendaraan setelah memverifikasi aturan bisnis: tidak boleh null,
     * plat tidak boleh duplikat, dan zona untuk jenis tersebut tidak boleh penuh.
     *
     * @param kendaraan objek kendaraan yang akan diparkir
     * @throws InputTidakValidException jika salah satu aturan bisnis dilanggar
     */
    public void tambahKendaraan(Kendaraan kendaraan) throws InputTidakValidException {
        if (kendaraan == null) {
            throw new InputTidakValidException("Kendaraan tidak boleh kosong!");
        }
        if (platSudahAda(kendaraan.getPlatNomor())) {
            throw new InputTidakValidException("Plat " + kendaraan.getPlatNomor() + " sudah terparkir!");
        }
        if (zonaPenuh(kendaraan.getJenis())) {
            throw new InputTidakValidException("Zona parkir " + kendaraan.getJenis() + " sudah penuh!");
        }
        daftarKendaraan.add(kendaraan);
    }

    /** @return true jika plat tersebut sedang terparkir (tidak peka huruf besar/kecil) */
    public boolean platSudahAda(String plat) {
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(plat.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * @param plat plat nomor yang dicari
     * @return kendaraan yang ditemukan
     * @throws KendaraanTidakDitemukanException jika tidak ada kendaraan dengan plat tersebut
     */
    public Kendaraan cariKendaraan(String plat) throws KendaraanTidakDitemukanException {
        String kunci = (plat == null) ? "" : plat.trim();
        for (Kendaraan k : daftarKendaraan) {
            if (k.getPlatNomor().equalsIgnoreCase(kunci)) {
                return k;
            }
        }
        throw new KendaraanTidakDitemukanException(kunci);
    }

    /**
     * @param kataKunci kata kunci (jenis, plat, atau pemilik); kosong berarti semua
     * @return salinan daftar kendaraan yang cocok
     */
    public List<Kendaraan> cariKendaraanList(String kataKunci) {
        String kunci = (kataKunci == null) ? "" : kataKunci.trim().toLowerCase();
        List<Kendaraan> hasil = new ArrayList<>();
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

    /** @return true jika kendaraan ada dan berhasil dihapus */
    public boolean hapusKendaraan(Kendaraan kendaraan) {
        return daftarKendaraan.remove(kendaraan);
    }

    /** @return daftar read-only agar enkapsulasi terjaga (perubahan hanya lewat aturan bisnis) */
    public List<Kendaraan> getDaftarKendaraan() {
        return Collections.unmodifiableList(daftarKendaraan);
    }

    public int getJumlahKendaraan() {
        return daftarKendaraan.size();
    }

    // ================= MEMBER =================

    /**
     * @param member member baru
     * @throws InputTidakValidException jika null atau plat sudah terdaftar sebagai member
     */
    public void tambahMember(Member member) throws InputTidakValidException {
        if (member == null) {
            throw new InputTidakValidException("Member tidak boleh kosong!");
        }
        if (dataMember.containsKey(member.getPlatNomor())) {
            throw new InputTidakValidException("Plat " + member.getPlatNomor() + " sudah terdaftar sebagai member!");
        }
        dataMember.put(member.getPlatNomor(), member);
    }

    /** @return member pemilik plat tersebut, atau null jika bukan member */
    public Member cariMember(String plat) {
        if (plat == null) {
            return null;
        }
        return dataMember.get(plat.trim().toUpperCase());
    }

    /** @return daftar member read-only, diurutkan berdasarkan plat */
    public List<Member> getDaftarMember() {
        List<Member> hasil = new ArrayList<>(dataMember.values());
        hasil.sort((a, b) -> a.getPlatNomor().compareTo(b.getPlatNomor()));
        return Collections.unmodifiableList(hasil);
    }

    public int getJumlahMember() {
        return dataMember.size();
    }

    // ================= ZONA & STATISTIK =================

    /**
     * @param jenis salah satu konstanta JENIS_* pada {@link Kendaraan}
     * @return kapasitas slot zona tersebut
     * @throws IllegalArgumentException jika jenis tidak dikenal
     */
    public int getKapasitas(String jenis) {
        ZonaParkir z = zona.get(jenis);
        if (z == null) {
            throw new IllegalArgumentException("Jenis kendaraan tidak dikenal: " + jenis);
        }
        return z.getKapasitas();
    }

    /** @return jumlah kendaraan dengan jenis tersebut yang sedang parkir */
    public int getJumlahTerisi(String jenis) {
        int n = 0;
        for (Kendaraan k : daftarKendaraan) {
            if (k.getJenis().equals(jenis)) {
                n++;
            }
        }
        return n;
    }

    /** @return true jika zona jenis tersebut sudah penuh */
    public boolean zonaPenuh(String jenis) {
        return getJumlahTerisi(jenis) >= getKapasitas(jenis);
    }

    /** @return tingkat keterisian zona, 0.0 (kosong) sampai 1.0 (penuh) */
    public double getOkupansi(String jenis) {
        return (double) getJumlahTerisi(jenis) / getKapasitas(jenis);
    }

    /** @return total tarif normal seluruh kendaraan yang sedang parkir */
    public double getTotalPendapatan() {
        double total = 0;
        for (Kendaraan k : daftarKendaraan) {
            total += k.hitungTarif();
        }
        return total;
    }

    /** @return pendapatan (tarif normal) per jenis kendaraan, urut Mobil, Motor, Truk */
    public Map<String, Double> getPendapatanPerJenis() {
        Map<String, Double> hasil = new LinkedHashMap<>();
        for (String jenis : zona.keySet()) {
            hasil.put(jenis, 0.0);
        }
        for (Kendaraan k : daftarKendaraan) {
            hasil.merge(k.getJenis(), k.hitungTarif(), Double::sum);
        }
        return Collections.unmodifiableMap(hasil);
    }

    // ================= TRANSAKSI & LOG (File I/O teks) =================

    /**
     * Memproses kendaraan keluar: mencari kendaraan, memeriksa status member,
     * menghitung tarif, lalu mencatat transaksi ke berkas log.
     *
     * @param plat plat nomor kendaraan yang keluar
     * @return struk transaksi siap tampil
     * @throws KendaraanTidakDitemukanException jika plat tidak terdaftar
     * @throws InputTidakValidException         jika data transaksi tidak konsisten
     * @throws IOException                      jika gagal menulis berkas log
     */
    public String prosesKeluar(String plat)
            throws KendaraanTidakDitemukanException, InputTidakValidException, IOException {
        Kendaraan kendaraan = cariKendaraan(plat);
        Member member = cariMember(kendaraan.getPlatNomor());
        TransaksiParkir transaksi = new TransaksiParkir(hitungTransaksiTercatat() + 1, kendaraan, member);
        tulisBarisLog(transaksi.getBarisLog(LocalDateTime.now()));
        return transaksi.getStruk() + "\n[FILE] Transaksi dicatat ke " + fileLog;
    }

    private void tulisBarisLog(String baris) throws IOException {
        // mode append (true) agar log lama tidak terhapus; try-with-resources menutup file otomatis
        try (FileWriter pipaTulis = new FileWriter(fileLog, true)) {
            pipaTulis.write(baris + "\n");
        }
    }

    private int hitungTransaksiTercatat() throws IOException {
        File berkas = new File(fileLog);
        if (!berkas.exists()) {
            return 0;
        }
        int jumlah = 0;
        for (String baris : Files.readAllLines(berkas.toPath())) {
            if (!baris.trim().isEmpty()) {
                jumlah++;
            }
        }
        return jumlah;
    }

    /**
     * @return seluruh isi log, atau pesan informasi jika log belum dibuat
     * @throws IOException jika berkas ada tetapi gagal dibaca
     */
    public String bacaLogTransaksi() throws IOException {
        File berkas = new File(fileLog);
        if (!berkas.exists()) {
            return "Belum ada log transaksi (file " + fileLog + " belum dibuat).";
        }
        StringBuilder sb = new StringBuilder();
        int jumlah = 0;
        for (String baris : Files.readAllLines(berkas.toPath())) {
            sb.append(baris).append("\n");
            if (!baris.trim().isEmpty()) {
                jumlah++;
            }
        }
        return sb.append("\nTotal ").append(jumlah).append(" transaksi tercatat.").toString();
    }

    // ================= PERSISTENSI (Serialization) =================

    /**
     * Menyimpan seluruh kendaraan dan member ke berkas biner.
     *
     * @throws IOException jika gagal menulis berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileData))) {
            oos.writeObject(daftarKendaraan);
            oos.writeObject(dataMember);
        }
    }

    /**
     * Memuat kendaraan dan member dari berkas biner. Data di memori hanya diganti
     * jika kedua objek berhasil dibaca (atomik).
     *
     * @return true jika berkas ada dan berhasil dimuat, false jika berkas belum ada
     * @throws IOException            jika berkas rusak atau tidak bisa dibaca
     * @throws ClassNotFoundException jika class pada berkas tidak ditemukan (misalnya paket sudah dipindah)
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(fileData);
        if (!berkas.exists()) {
            return false;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(berkas))) {
            ArrayList<Kendaraan> kendaraanMuat = (ArrayList<Kendaraan>) ois.readObject();
            HashMap<String, Member> memberMuat = (HashMap<String, Member>) ois.readObject();
            this.daftarKendaraan = kendaraanMuat;
            this.dataMember = memberMuat;
        }
        return true;
    }

    // ================= DATA AWAL =================

    /** Mengisi data contoh agar aplikasi tidak kosong saat pertama dijalankan. */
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
            throw new IllegalStateException("Data awal tidak valid: " + e.getMessage(), e);
        }
    }
}
