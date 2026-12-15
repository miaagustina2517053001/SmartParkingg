package com.mycompany.smartparkingg;

import java.util.InputMismatchException;
import java.util.Scanner;

public class SmartParkingg {
    
    static Parkiran parkiran = new Parkiran("SmartParking Kampus");
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            TransaksiParkir.muatCounterDariLog();
          
            if (!parkiran.muatDataDariFile()) {
                isiDataAwal();
            }
            parkiran.bukaParkiran();
            int pilihan = -1;
            do {
                try {
                    tampilkanMenu();
                    pilihan = bacaInt("Pilih menu : ");
                    switch (pilihan) {
                        case 1: tambahMobil(); break;
                        case 2: tambahMotor(); break;
                        case 3: tambahTruk(); break;
                        case 4: parkiran.lihatSemuaKendaraan(); break;
                        case 5: transaksiKeluar(); break;
                        case 6: demoOverloading(); break;
                        case 7: layananTambahan(); break;
                        case 8: tampilkanAreaParkir(); break;
                        case 9: menuCariKendaraan(); break;
                        case 10: menuMember(); break;
                        case 11: parkiran.bukaParkiran(); break;
                        case 12: parkiran.simpanDataKeFile(); break;
                        case 13: parkiran.muatDataDariFile(); break;
                        case 14: parkiran.bacaLogTransaksi(); break;
                        case 0:
                            parkiran.simpanDataKeFile(); // simpan otomatis sebelum keluar
                            System.out.println("Terima kasih telah menggunakan SmartParking!");
                            break;
                        default: System.out.println("Menu tidak tersedia!");
                    }
                } catch (InputMismatchException e) {
                    System.out.println("[ERROR] Terjadi Kesalahan: " + e.getMessage());
                } catch (InputTidakValidException e) {
                    System.out.println("[ERROR] Input tidak valid: " + e.getMessage());
                } catch (KendaraanTidakDitemukanException e) {
                    System.out.println("[ERROR] Pencarian gagal: " + e.getMessage());
                } finally {
                    if (pilihan != 0) {
                        System.out.println("[FINALLY] Proses menu selesai, kembali ke menu utama.");
                    }
                }
            } while (pilihan != 0);
        } finally {
            System.out.println("[FINALLY] Menutup Scanner untuk mencegah kebocoran memori.");
            input.close();
        }
    }

    static void tampilkanMenu() {
        System.out.println("\n============================================");
        System.out.println("           SMARTPARKING SYSTEM");
        System.out.println("============================================");
        System.out.println("1. Parkir Mobil");
        System.out.println("2. Parkir Motor");
        System.out.println("3. Parkir Truk");
        System.out.println("4. Tampilkan Semua Kendaraan");
        System.out.println("5. Transaksi Kendaraan Keluar (Association)");
        System.out.println("6. Demo Method Overloading hitungTarif()");
        System.out.println("7. Layanan Tambahan (Interface + instanceof)");
        System.out.println("8. Info Area Parkir (Abstract Method)");
        System.out.println("9. Cari Kendaraan berdasarkan Plat (Custom Exception)");
        System.out.println("10. Kelola Member Parkir (Aggregation)");
        System.out.println("11. Info Zona Parkir (Composition)");
        System.out.println("12. Simpan Data ke File (Serialization)");
        System.out.println("13. Muat Data dari File (Deserialization)");
        System.out.println("14. Lihat Log Transaksi (File Teks)");
        System.out.println("0. Keluar (data disimpan otomatis)");
        System.out.println("============================================");
    }

    static void isiDataAwal() {
        try {
            parkiran.tambahKendaraan(new ParkirMobil("B 1234 ABC", "Budi", 3, 4));
            parkiran.tambahKendaraan(new ParkirMotor("BE 5678 XY", "Siti", 2, 150));
            parkiran.tambahKendaraan(new ParkirTruk("BE 9012 TR", "Joko", 5, 8.0));
            parkiran.tambahKendaraan(new ParkirMobil("BE 3456 DE", "Rina", 1, 5));
            parkiran.tambahKendaraan(new ParkirMotor("BE 7890 GH", "Andi", 4, 125));

            parkiran.tambahMember(new Member("B 1234 ABC", "Budi"));
            parkiran.tambahMember(new Member("BE 5678 XY", "Siti"));
            parkiran.tambahMember(new Member("BE 3456 DE", "Rina"));
        } catch (InputTidakValidException e) {
            System.out.println("[ERROR] Gagal mengisi data awal: " + e.getMessage());
        }
    }

    static void tambahMobil() throws InputTidakValidException {
        String plat = bacaString("Plat Nomor   : ");
        String pemilik = bacaString("Pemilik      : ");
        int jam = bacaInt("Lama Parkir (jam) : ");
        int pintu = bacaInt("Jumlah Pintu : ");
        parkiran.tambahKendaraan(new ParkirMobil(plat, pemilik, jam, pintu));
        System.out.println("Mobil berhasil diparkir.");
    }

    static void tambahMotor() throws InputTidakValidException {
        String plat = bacaString("Plat Nomor   : ");
        String pemilik = bacaString("Pemilik      : ");
        int jam = bacaInt("Lama Parkir (jam) : ");
        int cc = bacaInt("Kapasitas (cc) : ");
        parkiran.tambahKendaraan(new ParkirMotor(plat, pemilik, jam, cc));
        System.out.println("Motor berhasil diparkir.");
    }

    static void tambahTruk() throws InputTidakValidException {
        String plat = bacaString("Plat Nomor   : ");
        String pemilik = bacaString("Pemilik      : ");
        int jam = bacaInt("Lama Parkir (jam) : ");
        double ton = bacaDouble("Tonase (ton) : ");
        parkiran.tambahKendaraan(new ParkirTruk(plat, pemilik, jam, ton));
        System.out.println("Truk berhasil diparkir.");
    }

    static Kendaraan pilihKendaraan(String pesan) {
        if (parkiran.getJumlahKendaraan() == 0) {
            System.out.println("Belum ada kendaraan yang parkir.");
            return null;
        }
        parkiran.ringkasanDaftar();
        int no = bacaInt(pesan);
        if (no < 1 || no > parkiran.getJumlahKendaraan()) {
            System.out.println("Nomor tidak valid!");
            return null;
        }
        return parkiran.getKendaraan(no - 1);
    }

    static void transaksiKeluar() throws InputTidakValidException {
        Kendaraan k = pilihKendaraan("Pilih nomor kendaraan yang keluar : ");
        if (k == null) return;
        Member m = parkiran.cariMember(k.getPlatNomor()); // null jika bukan member
        TransaksiParkir transaksi = new TransaksiParkir();
        transaksi.prosesKeluar(k, m);
    }

    static void demoOverloading() {
        Kendaraan k = pilihKendaraan("Pilih nomor kendaraan : ");
        if (k == null) return;
        int jam = bacaInt("Simulasi lama parkir (jam) : ");
        System.out.println("\nKendaraan : " + k.getJenis() + " - " + k.getPlatNomor());
        System.out.printf("hitungTarif()              : Rp%,.0f%n", k.hitungTarif());
        System.out.printf("hitungTarif(%d)             : Rp%,.0f%n", jam, k.hitungTarif(jam));
        System.out.printf("hitungTarif(%d, 20.0)       : Rp%,.0f (diskon 20%%)%n", jam, k.hitungTarif(jam, 20.0));
        System.out.printf("hitungTarif(%d, true)       : Rp%,.0f (member)%n", jam, k.hitungTarif(jam, true));
    }

    static void tampilkanAreaParkir() {
        if (parkiran.getJumlahKendaraan() == 0) {
            System.out.println("Belum ada kendaraan yang parkir.");
            return;
        }
        System.out.println("\n=========== INFO AREA PARKIR ===========");
        for (int i = 0; i < parkiran.getJumlahKendaraan(); i++) {
            Kendaraan k = parkiran.getKendaraan(i);
            System.out.println((i + 1) + ". " + k.getJenis() + " - " + k.getPlatNomor());
            k.infoAreaParkir();
        }
    }

    static void layananTambahan() {
        Kendaraan k = pilihKendaraan("Pilih nomor kendaraan : ");
        if (k == null) return;
        System.out.println("\n>>> LAYANAN TAMBAHAN: " + k.getJenis() + " - " + k.getPlatNomor());
        k.infoAreaParkir();

        if (k instanceof DapatDicuci) {
            DapatDicuci d = (DapatDicuci) k;
            d.cuciKendaraan();
        } else {
            System.out.println("-> " + k.getJenis() + " ini tidak menyediakan layanan cuci.");
        }

        if (k instanceof DapatDiperiksa) {
            DapatDiperiksa p = (DapatDiperiksa) k;
            p.periksaKendaraan();
        } else {
            System.out.println("-> " + k.getJenis() + " ini tidak memerlukan pemeriksaan khusus.");
        }
    }

    static void menuCariKendaraan() throws KendaraanTidakDitemukanException {
        String plat = bacaString("Masukkan plat nomor yang dicari : ");
        Kendaraan k = parkiran.cariKendaraan(plat);
        System.out.println("\nKendaraan ditemukan!");
        k.tampilkanInfo();
    }

    static void menuMember() throws InputTidakValidException {
        System.out.println("\n----------- KELOLA MEMBER PARKIR -----------");
        System.out.println("1. Tambah Member Baru");
        System.out.println("2. Cari Member");
        System.out.println("3. Tampilkan Semua Member");
        int opsi = bacaInt("Pilih opsi : ");

        if (opsi == 1) {
            String plat = bacaString("Plat Nomor (Key) : ");
            String nama = bacaString("Nama Member      : ");
            if (plat.isEmpty() || nama.isEmpty()) {
                throw new InputTidakValidException("Plat nomor dan nama member tidak boleh kosong!");
            }
            parkiran.tambahMember(new Member(plat, nama));
            System.out.println("Member berhasil ditambahkan.");
        } else if (opsi == 2) {
            String plat = bacaString("Plat Nomor yang dicari : ");
            Member m = parkiran.cariMember(plat);
            if (m != null) {
                System.out.println("Member ditemukan -> " + m.getPlatNomor() + " : " + m.getNama());
            } else {
                System.out.println("Plat " + plat.toUpperCase() + " tidak terdaftar sebagai member.");
            }
        } else if (opsi == 3) {
            parkiran.lihatSemuaMember();
        } else {
            System.out.println("Opsi tidak tersedia!");
        }
    }

 
    static int bacaInt(String pesan) {
        System.out.print(pesan);
        String s = input.nextLine().trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka bulat! (Anda mengetik: \"" + s + "\")");
        }
    }

    static double bacaDouble(String pesan) {
        System.out.print(pesan);
        String s = input.nextLine().trim().replace(',', '.');
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka! (Anda mengetik: \"" + s + "\")");
        }
    }

    static String bacaString(String pesan) {
        System.out.print(pesan);
        return input.nextLine().trim();
    }
}