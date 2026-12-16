package com.mycompany.smartparkingg;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

// Controller untuk DashboardView.fxml
public class DashboardController {

    // ===== Referensi ke model (diisi lewat setData) =====
    private Parkiran parkiran;
    private Runnable aksiLogout;

    // ===== Konstanta validasi =====
    private static final String REGEX_PLAT = "^[A-Z]{1,2}\\s?\\d{1,4}\\s?[A-Z]{0,3}$";
    private static final String REGEX_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final String GAYA_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";

    // ===== @FXML: nama variabel WAJIB sama dengan fx:id di DashboardView.fxml =====
    // Navbar & status bar
    @FXML private Label lblPetugas;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;

    // Tab 1: Input Kendaraan
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbMobil;
    @FXML private RadioButton rbMotor;
    @FXML private RadioButton rbTruk;
    @FXML private TextField tfPlat;
    @FXML private TextField tfPemilik;
    @FXML private TextField tfJam;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private DatePicker dpTanggal;
    @FXML private ComboBox<String> cbKeperluan;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkMember;
    @FXML private Label lblErrPlat;
    @FXML private Label lblErrPemilik;
    @FXML private Label lblErrJam;
    @FXML private Label lblErrKhusus;
    @FXML private Label lblErrTanggal;
    @FXML private Label lblErrKeperluan;
    @FXML private Label lblErrCatatan;

    // Tab 2: Data Kendaraan
    @FXML private TextField tfCari;
    @FXML private ListView<Kendaraan> lvKendaraan;
    @FXML private Label lblJumlah;

    // Tab 3: Member
    @FXML private TextField tfPlatMember;
    @FXML private TextField tfNamaMember;
    @FXML private TextField tfEmailMember;
    @FXML private Label lblErrPlatMember;
    @FXML private Label lblErrNamaMember;
    @FXML private Label lblErrEmailMember;
    @FXML private TextArea taMember;

    // Tab 4: Transaksi & Log
    @FXML private TextField tfPlatKeluar;
    @FXML private Label lblErrPlatKeluar;
    @FXML private TextArea taHasil;

    // ================= INISIALISASI =================
    // Dipanggil otomatis oleh FXMLLoader setelah seluruh @FXML selesai disuntikkan
    @FXML
    public void initialize() {
        cbKeperluan.getItems().addAll("Kuliah", "Kerja / Dinas", "Tamu / Kunjungan", "Lainnya");
        dpTanggal.setValue(LocalDate.now());

        // Tampilan tiap baris ListView: pakai getInfoTeks() milik Kendaraan
        lvKendaraan.setCellFactory(lv -> new ListCell<Kendaraan>() {
            @Override
            protected void updateItem(Kendaraan k, boolean kosong) {
                super.updateItem(k, kosong);
                setText(kosong || k == null ? null : k.getInfoTeks());
                setStyle("-fx-font-family: 'Consolas', 'Monospaced';");
            }
        });
    }

    // Dipanggil dari SmartParkingGUI setelah FXML berhasil dimuat
    public void setData(Parkiran parkiran, String petugas, Runnable aksiLogout) {
        this.parkiran = parkiran;
        this.aksiLogout = aksiLogout;
        lblPetugas.setText("Petugas: " + petugas);
        tfCari.clear();
        segarkanSemua();
        setStatus("Login berhasil. Selamat datang, " + petugas + ".", true);
    }

    // ================= EVENT HANDLING =================

    // ActionEvent + getSource(): RadioButton jenis kendaraan (satu handler untuk 3 radio)
    @FXML
    private void handleJenisBerubah(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();
        perbaruiLabelKhusus(sumber.getText());
        setStatus("Jenis kendaraan dipilih: " + sumber.getText(), true);
    }

    // ActionEvent + getSource(): dua tombol (Simpan & Reset) memakai satu handler
    @FXML
    private void handleOperasi(ActionEvent event) {
        Button sumberTombol = (Button) event.getSource();
        if ("btnSimpan".equals(sumberTombol.getId())) {
            prosesTambahKendaraan();
        } else if ("btnReset".equals(sumberTombol.getId())) {
            resetFormKendaraan();
            setStatus("Form dikosongkan.", true);
        }
    }

    // KeyEvent + getCode()/getSource(): Enter = kirim form, ESC = reset form
    @FXML
    private void handleTombolKeyboard(KeyEvent event) {
        Object sumber = event.getSource();
        if (event.getCode() == KeyCode.ENTER) {
            if (sumber == tfPlatMember || sumber == tfNamaMember || sumber == tfEmailMember) {
                prosesTambahMember();
            } else if (sumber == tfPlatKeluar) {
                handleProsesKeluar();
            } else {
                prosesTambahKendaraan();
            }
        } else if (event.getCode() == KeyCode.ESCAPE && sumber != tfPlatKeluar) {
            if (sumber == tfPlatMember || sumber == tfNamaMember || sumber == tfEmailMember) {
                bersihkanFormMember();
            } else {
                resetFormKendaraan();
            }
            setStatus("Form dikosongkan (ESC).", true);
        }
    }

    // KeyEvent + getCharacter() + consume(): hanya angka yang boleh diketik di kolom jam
    @FXML
    private void handleKetikAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && !karakter.matches("\\d")) {
            event.consume(); // batalkan karakter non-angka
        }
    }

    // KeyEvent: live search saat mengetik, ESC membersihkan pencarian
    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
        }
        segarkanDaftar();
        setStatus("Filter pencarian: \"" + tfCari.getText() + "\"", true);
    }

    // MouseEvent: klik ganda = detail (Alert INFORMATION), klik kanan = layanan (ChoiceDialog)
    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        Kendaraan k = lvKendaraan.getSelectionModel().getSelectedItem();
        if (k == null) {
            return;
        }
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.info("Detail Kendaraan", k.getDetailTeks());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            handleLayanan();
        }
    }

    // ================= TAB 1: TAMBAH KENDARAAN (VALIDASI + ERROR HANDLING) =================
    private void prosesTambahKendaraan() {
        bersihkanErrorKendaraan();
        try {
            String jenis = getJenisTerpilih();
            String plat = tfPlat.getText().trim().toUpperCase();
            String pemilik = tfPemilik.getText().trim();
            String catatan = taCatatan.getText().trim();
            LocalDate tanggal = dpTanggal.getValue();
            String keperluan = cbKeperluan.getValue();
            boolean valid = true;

            // Validasi 1 - Presence, 2 - Format Regex, 3 - Duplikasi (aturan bisnis)
            if (plat.isEmpty()) {
                tandaiError(tfPlat, lblErrPlat, "Plat nomor wajib diisi.");
                valid = false;
            } else if (!plat.matches(REGEX_PLAT)) {
                tandaiError(tfPlat, lblErrPlat, "Format plat tidak valid (contoh: BE 1234 AB).");
                valid = false;
            } else if (parkiran.platSudahAda(plat)) {
                tandaiError(tfPlat, lblErrPlat, "Plat " + plat + " sudah terparkir.");
                valid = false;
            }

            // Validasi Presence + Length + pola huruf
            if (pemilik.isEmpty()) {
                tandaiError(tfPemilik, lblErrPemilik, "Nama pemilik wajib diisi.");
                valid = false;
            } else if (pemilik.length() < 3) {
                tandaiError(tfPemilik, lblErrPemilik, "Nama pemilik minimal 3 karakter.");
                valid = false;
            } else if (!pemilik.matches("[A-Za-z .']+")) {
                tandaiError(tfPemilik, lblErrPemilik, "Nama hanya boleh berisi huruf.");
                valid = false;
            }

            // Validasi Tipe Data + Rentang (Range)
            Integer jam = bacaInt(tfJam, lblErrJam, "Lama parkir", 1, 72);
            if (jam == null) valid = false;

            Integer pintuAtauCc = null;
            Double tonase = null;
            if ("Mobil".equals(jenis)) {
                pintuAtauCc = bacaInt(tfKhusus, lblErrKhusus, "Jumlah pintu", 2, 6);
                if (pintuAtauCc == null) valid = false;
            } else if ("Motor".equals(jenis)) {
                pintuAtauCc = bacaInt(tfKhusus, lblErrKhusus, "Kapasitas mesin", 50, 2000);
                if (pintuAtauCc == null) valid = false;
            } else {
                tonase = bacaDouble(tfKhusus, lblErrKhusus, "Tonase", 0.1, 50);
                if (tonase == null) valid = false;
            }

            // Validasi pilihan wajib (DatePicker & ComboBox tidak boleh null) + rentang tanggal
            if (tanggal == null) {
                tandaiError(dpTanggal, lblErrTanggal, "Tanggal masuk wajib dipilih.");
                valid = false;
            } else if (tanggal.isAfter(LocalDate.now())) {
                tandaiError(dpTanggal, lblErrTanggal, "Tanggal masuk tidak boleh di masa depan.");
                valid = false;
            }
            if (keperluan == null) {
                tandaiError(cbKeperluan, lblErrKeperluan, "Keperluan wajib dipilih.");
                valid = false;
            }
            if (catatan.length() > 100) {
                tandaiError(taCatatan, lblErrCatatan, "Catatan maksimal 100 karakter (sekarang " + catatan.length() + ").");
                valid = false;
            }

            if (!valid) {
                DialogHelper.peringatan("Validasi Gagal", "Data belum lengkap/benar.\nPeriksa kolom yang bertanda merah.");
                setStatus("Validasi gagal: periksa kolom bertanda merah.", false);
                return;
            }

            // Validasi aturan bisnis: kapasitas zona
            if (parkiran.zonaPenuh(jenis)) {
                DialogHelper.peringatan("Zona Penuh", "Zona parkir " + jenis + " sudah penuh ("
                        + parkiran.getKapasitas(jenis) + " slot).");
                setStatus("Zona " + jenis + " penuh.", false);
                return;
            }

            // Pembuatan objek (Custom Exception InputTidakValidException bisa dilempar di sini)
            Kendaraan k;
            if ("Mobil".equals(jenis)) {
                k = new ParkirMobil(plat, pemilik, jam, pintuAtauCc);
            } else if ("Motor".equals(jenis)) {
                k = new ParkirMotor(plat, pemilik, jam, pintuAtauCc);
            } else {
                k = new ParkirTruk(plat, pemilik, jam, tonase);
            }
            k.setTanggalMasuk(tanggal);
            k.setKeperluan(keperluan);
            k.setCatatan(catatan);

            // Alert CONFIRMATION (Optional<ButtonType> ada di DialogHelper.konfirmasi)
            boolean setuju = DialogHelper.konfirmasi("Konfirmasi Simpan",
                    "Parkirkan " + jenis + " " + plat + "?",
                    "Pemilik : " + pemilik + "\nLama    : " + jam + " jam\nTarif   : "
                    + String.format("Rp%,.0f", k.hitungTarif()));
            if (!setuju) {
                setStatus("Penyimpanan dibatalkan oleh pengguna.", false);
                return;
            }

            parkiran.tambahKendaraan(k);

            // CheckBox: daftarkan member jika dicentang dan belum terdaftar
            String infoMember = "";
            if (chkMember.isSelected()) {
                if (parkiran.cariMember(plat) == null) {
                    parkiran.tambahMember(new Member(plat, pemilik));
                    infoMember = "\nPlat juga terdaftar sebagai member.";
                } else {
                    infoMember = "\nPlat sudah terdaftar sebagai member sebelumnya.";
                }
            }

            resetFormKendaraan();
            segarkanSemua();
            DialogHelper.info("Berhasil", jenis + " " + plat + " berhasil diparkir." + infoMember);
            setStatus("Sukses: " + jenis + " " + plat + " berhasil diparkir.", true);

        } catch (NumberFormatException e) {
            DialogHelper.error("Kesalahan Input", "Kolom angka hanya boleh berisi angka.");
            setStatus("Error: format angka salah.", false);
        } catch (InputTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        } catch (NullPointerException e) {
            DialogHelper.error("Kesalahan Sistem", "Ada data yang belum terisi dengan benar. Silakan coba lagi.");
            e.printStackTrace();
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
        }
    }

    // Helper validasi: baca bilangan bulat + cek presence, tipe, dan rentang. Mengembalikan null jika gagal.
    private Integer bacaInt(TextField tf, Label err, String nama, int min, int max) {
        String s = tf.getText().trim();
        if (s.isEmpty()) {
            tandaiError(tf, err, nama + " wajib diisi.");
            return null;
        }
        try {
            int n = Integer.parseInt(s);
            if (n < min || n > max) {
                tandaiError(tf, err, nama + " harus antara " + min + " dan " + max + ".");
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            tandaiError(tf, err, nama + " harus berupa angka bulat.");
            return null;
        }
    }

    private Double bacaDouble(TextField tf, Label err, String nama, double min, double max) {
        String s = tf.getText().trim().replace(',', '.');
        if (s.isEmpty()) {
            tandaiError(tf, err, nama + " wajib diisi.");
            return null;
        }
        try {
            double n = Double.parseDouble(s);
            if (n < min || n > max) {
                tandaiError(tf, err, nama + " harus antara " + min + " dan " + max + ".");
                return null;
            }
            return n;
        } catch (NumberFormatException e) {
            tandaiError(tf, err, nama + " harus berupa angka.");
            return null;
        }
    }

    // ================= TAB 2: DATA KENDARAAN (ALERT & DIALOG) =================

    // TextInputDialog: ubah lama parkir
    @FXML
    private void handleUbahJam() {
        Kendaraan k = lvKendaraan.getSelectionModel().getSelectedItem();
        if (k == null) {
            DialogHelper.peringatan("Belum Memilih", "Pilih satu kendaraan pada daftar terlebih dahulu.");
            return;
        }
        Optional<String> hasil = DialogHelper.inputTeks("Ubah Lama Parkir",
                "Kendaraan " + k.getPlatNomor(), "Lama parkir baru (jam):", String.valueOf(k.getLamaParkir()));
        hasil.ifPresent(teks -> {
            try {
                int jamBaru = Integer.parseInt(teks.trim());
                if (jamBaru < 1 || jamBaru > 72) {
                    throw new IllegalArgumentException("Lama parkir harus antara 1 dan 72 jam.");
                }
                k.setLamaParkir(jamBaru);
                segarkanSemua();
                DialogHelper.info("Berhasil", "Lama parkir " + k.getPlatNomor() + " diubah menjadi " + jamBaru + " jam.");
                setStatus("Lama parkir " + k.getPlatNomor() + " diperbarui.", true);
            } catch (NumberFormatException e) {
                DialogHelper.error("Kesalahan Input", "Lama parkir harus berupa angka bulat.");
            } catch (IllegalArgumentException e) {
                DialogHelper.peringatan("Di Luar Rentang", e.getMessage());
            }
        });
    }

    // Alert CONFIRMATION sebelum aksi destruktif
    @FXML
    private void handleHapus() {
        Kendaraan k = lvKendaraan.getSelectionModel().getSelectedItem();
        if (k == null) {
            DialogHelper.peringatan("Belum Memilih", "Pilih satu kendaraan pada daftar terlebih dahulu.");
            return;
        }
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Data Kendaraan",
                "Apakah Anda yakin ingin menghapus " + k.getJenis() + " " + k.getPlatNomor() + "?");
        if (setuju) {
            parkiran.hapusKendaraan(k);
            segarkanSemua();
            DialogHelper.info("Terhapus", "Data kendaraan " + k.getPlatNomor() + " telah dihapus.");
            setStatus("Kendaraan " + k.getPlatNomor() + " dihapus.", true);
        } else {
            setStatus("Penghapusan dibatalkan.", false);
        }
    }

    // ChoiceDialog<String>: pilih layanan, memakai interface + instanceof dari modul sebelumnya
    @FXML
    private void handleLayanan() {
        Kendaraan k = lvKendaraan.getSelectionModel().getSelectedItem();
        if (k == null) {
            DialogHelper.peringatan("Belum Memilih", "Pilih satu kendaraan pada daftar terlebih dahulu.");
            return;
        }
        List<String> opsi = List.of("Info Area Parkir", "Cuci Kendaraan", "Periksa Kendaraan");
        Optional<String> pilihan = DialogHelper.pilih("Layanan Tambahan",
                k.getJenis() + " - " + k.getPlatNomor(), "Pilih layanan:", opsi.get(0), opsi);

        if (pilihan.isEmpty()) {
            setStatus("Pemilihan layanan dibatalkan.", false);
            return;
        }
        String layanan = pilihan.get();
        if ("Info Area Parkir".equals(layanan)) {
            DialogHelper.info(layanan, tangkapOutput(k::infoAreaParkir));
        } else if ("Cuci Kendaraan".equals(layanan)) {
            if (k instanceof DapatDicuci) {
                DialogHelper.info(layanan, tangkapOutput(() -> ((DapatDicuci) k).cuciKendaraan()));
            } else {
                DialogHelper.peringatan(layanan, k.getJenis() + " ini tidak menyediakan layanan cuci.");
            }
        } else {
            if (k instanceof DapatDiperiksa) {
                DialogHelper.info(layanan, tangkapOutput(() -> ((DapatDiperiksa) k).periksaKendaraan()));
            } else {
                DialogHelper.peringatan(layanan, k.getJenis() + " ini tidak memerlukan pemeriksaan khusus.");
            }
        }
    }

    // ================= TAB 3: MEMBER =================
    @FXML
    private void handleTambahMember() {
        prosesTambahMember();
    }

    private void prosesTambahMember() {
        bersihkanErrorMember();
        try {
            String plat = tfPlatMember.getText().trim().toUpperCase();
            String nama = tfNamaMember.getText().trim();
            String email = tfEmailMember.getText().trim();
            boolean valid = true;

            if (plat.isEmpty()) {
                tandaiError(tfPlatMember, lblErrPlatMember, "Plat nomor wajib diisi.");
                valid = false;
            } else if (!plat.matches(REGEX_PLAT)) {
                tandaiError(tfPlatMember, lblErrPlatMember, "Format plat tidak valid.");
                valid = false;
            } else if (parkiran.cariMember(plat) != null) {
                tandaiError(tfPlatMember, lblErrPlatMember, "Plat sudah terdaftar sebagai member.");
                valid = false;
            }

            if (nama.isEmpty()) {
                tandaiError(tfNamaMember, lblErrNamaMember, "Nama member wajib diisi.");
                valid = false;
            } else if (nama.length() < 3) {
                tandaiError(tfNamaMember, lblErrNamaMember, "Nama minimal 3 karakter.");
                valid = false;
            }

            if (email.isEmpty()) {
                tandaiError(tfEmailMember, lblErrEmailMember, "Email wajib diisi.");
                valid = false;
            } else if (!email.matches(REGEX_EMAIL)) {
                tandaiError(tfEmailMember, lblErrEmailMember, "Format email tidak valid.");
                valid = false;
            }

            if (!valid) {
                DialogHelper.peringatan("Validasi Gagal", "Data member belum lengkap/benar.");
                setStatus("Validasi member gagal.", false);
                return;
            }

            parkiran.tambahMember(new Member(plat, nama, email)); // bisa melempar InputTidakValidException
            bersihkanFormMember();
            segarkanSemua();
            DialogHelper.info("Berhasil", "Member " + nama + " (" + plat + ") berhasil didaftarkan.");
            setStatus("Member " + nama + " ditambahkan.", true);
        } catch (InputTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
        }
    }

    // ================= TAB 4: TRANSAKSI, LOG, FILE =================
    @FXML
    private void handleProsesKeluar() {
        lblErrPlatKeluar.setText("");
        tfPlatKeluar.setStyle("");
        String plat = tfPlatKeluar.getText().trim();
        if (plat.isEmpty()) {
            tandaiError(tfPlatKeluar, lblErrPlatKeluar, "Plat nomor wajib diisi.");
            return;
        }
        try {
            Kendaraan k = parkiran.cariKendaraan(plat);   // throws KendaraanTidakDitemukanException
            Member m = parkiran.cariMember(plat);         // null jika bukan member
            boolean setuju = DialogHelper.konfirmasi("Konfirmasi Transaksi",
                    "Proses keluar " + k.getJenis() + " " + k.getPlatNomor() + "?",
                    (m != null ? "Status: member a.n. " + m.getNama() : "Status: non-member"));
            if (!setuju) {
                setStatus("Transaksi dibatalkan.", false);
                return;
            }
            TransaksiParkir transaksi = new TransaksiParkir();
            taHasil.setText(transaksi.prosesKeluarTeks(k, m));
            tfPlatKeluar.clear();
            DialogHelper.info("Transaksi Berhasil", "Transaksi " + k.getPlatNomor() + " LUNAS dan dicatat ke log.");
            setStatus("Transaksi " + k.getPlatNomor() + " selesai.", true);
        } catch (KendaraanTidakDitemukanException e) {
            tandaiError(tfPlatKeluar, lblErrPlatKeluar, "Plat tidak ditemukan.");
            DialogHelper.error("Pencarian Gagal", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        } catch (InputTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleLihatLog() {
        taHasil.setText(parkiran.bacaLogTeks());
        setStatus("Menampilkan isi log_transaksi.txt.", true);
    }

    @FXML
    private void handleSimpanData() {
        parkiran.simpanDataKeFile();
        DialogHelper.info("Data Tersimpan", "Data disimpan ke " + Parkiran.FILE_DATA + ".");
        setStatus("Data disimpan (Serialization).", true);
    }

    @FXML
    private void handleMuatData() {
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Muat Data", "Timpa data yang sedang tampil?",
                "Perubahan yang belum disimpan akan hilang.");
        if (!setuju) {
            setStatus("Muat data dibatalkan.", false);
            return;
        }
        if (parkiran.muatDataDariFile()) {
            segarkanSemua();
            DialogHelper.info("Berhasil", "Data dimuat dari " + Parkiran.FILE_DATA + ".");
            setStatus("Data dimuat (Deserialization).", true);
        } else {
            DialogHelper.error("Gagal Memuat", "File " + Parkiran.FILE_DATA + " belum ada atau rusak.");
            setStatus("Gagal memuat data.", false);
        }
    }

    @FXML
    private void handleLogout() {
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari dashboard?",
                "Data akan disimpan otomatis sebelum kembali ke halaman login.");
        if (setuju && aksiLogout != null) {
            aksiLogout.run();
        }
    }

    // ================= METHOD PEMBANTU =================
    private String getJenisTerpilih() {
        RadioButton terpilih = (RadioButton) tgJenis.getSelectedToggle();
        return (terpilih == null) ? "Mobil" : terpilih.getText();
    }

    private void perbaruiLabelKhusus(String jenis) {
        if ("Mobil".equals(jenis)) {
            lblKhusus.setText("Jumlah Pintu:");
            tfKhusus.setPromptText("2 - 6");
        } else if ("Motor".equals(jenis)) {
            lblKhusus.setText("Kapasitas (cc):");
            tfKhusus.setPromptText("50 - 2000");
        } else {
            lblKhusus.setText("Tonase (ton):");
            tfKhusus.setPromptText("contoh: 8.5");
        }
        tfKhusus.clear();
        lblErrKhusus.setText("");
        tfKhusus.setStyle("");
    }

    private void tandaiError(Control komponen, Label lblError, String pesan) {
        komponen.setStyle(GAYA_ERROR);
        lblError.setText(pesan);
    }

    private void bersihkanErrorKendaraan() {
        Control[] kontrol = {tfPlat, tfPemilik, tfJam, tfKhusus, dpTanggal, cbKeperluan, taCatatan};
        Label[] label = {lblErrPlat, lblErrPemilik, lblErrJam, lblErrKhusus, lblErrTanggal, lblErrKeperluan, lblErrCatatan};
        for (Control c : kontrol) c.setStyle("");
        for (Label l : label) l.setText("");
    }

    private void bersihkanErrorMember() {
        tfPlatMember.setStyle("");
        tfNamaMember.setStyle("");
        tfEmailMember.setStyle("");
        lblErrPlatMember.setText("");
        lblErrNamaMember.setText("");
        lblErrEmailMember.setText("");
    }

    private void resetFormKendaraan() {
        bersihkanErrorKendaraan();
        tfPlat.clear();
        tfPemilik.clear();
        tfJam.clear();
        taCatatan.clear();
        dpTanggal.setValue(LocalDate.now());
        cbKeperluan.setValue(null);
        chkMember.setSelected(false);
        rbMobil.setSelected(true);
        perbaruiLabelKhusus("Mobil");
    }

    private void bersihkanFormMember() {
        bersihkanErrorMember();
        tfPlatMember.clear();
        tfNamaMember.clear();
        tfEmailMember.clear();
    }

    private void setStatus(String pesan, boolean sukses) {
        lblStatus.setStyle(sukses ? "-fx-text-fill: #15803d;" : "-fx-text-fill: #dc2626;");
        lblStatus.setText(pesan);
    }

    private void segarkanDaftar() {
        List<Kendaraan> hasil = parkiran.cariKendaraanList(tfCari.getText());
        lvKendaraan.getItems().setAll(hasil);
        lblJumlah.setText(hasil.size() + " kendaraan");
    }

    private void segarkanSemua() {
        segarkanDaftar();
        taMember.setText(parkiran.getSemuaMemberTeks());
        lblStatistik.setText(parkiran.getNama()
                + "  |  Mobil " + parkiran.getJumlahTerisi("Mobil") + "/" + parkiran.getKapasitas("Mobil")
                + "  |  Motor " + parkiran.getJumlahTerisi("Motor") + "/" + parkiran.getKapasitas("Motor")
                + "  |  Truk " + parkiran.getJumlahTerisi("Truk") + "/" + parkiran.getKapasitas("Truk")
                + "  |  Member " + parkiran.getJumlahMember());
    }

    // Method lama (infoAreaParkir, cuciKendaraan, periksaKendaraan) mencetak ke konsol;
    // output-nya ditangkap sementara agar bisa ditampilkan di Alert.
    private String tangkapOutput(Runnable aksi) {
        PrintStream asli = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            aksi.run();
        } finally {
            System.setOut(asli);
        }
        return buffer.toString(StandardCharsets.UTF_8).trim();
    }
}