package com.mycompany.smartparkingg.controller;

import com.mycompany.smartparkingg.model.DapatDicuci;
import com.mycompany.smartparkingg.model.DapatDiperiksa;
import com.mycompany.smartparkingg.model.InputTidakValidException;
import com.mycompany.smartparkingg.model.Kendaraan;
import com.mycompany.smartparkingg.model.KendaraanTidakDitemukanException;
import com.mycompany.smartparkingg.model.Member;
import com.mycompany.smartparkingg.model.ParkirMobil;
import com.mycompany.smartparkingg.model.ParkirMotor;
import com.mycompany.smartparkingg.model.ParkirTruk;
import com.mycompany.smartparkingg.model.Parkiran;
import com.mycompany.smartparkingg.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * Controller dashboard (DashboardView.fxml). Bertugas menerjemahkan event View menjadi
 * perintah ke Model ({@link Parkiran}), menangkap exception dari Model, lalu memperbarui View.
 * Controller tidak mengakses File I/O secara langsung.
 */
public class DashboardController {

    // ===== Introduce Constant: menggantikan magic number / magic string =====
    private static final String KELAS_ERROR = "error-field";
    private static final String KELAS_STATUS_OK = "status-ok";
    private static final String KELAS_STATUS_ERROR = "status-error";
    private static final String KELAS_GELAP = "gelap";
    private static final String KELAS_ZONA_PENUH = "zona-penuh";
    private static final String KELAS_ZONA_HAMPIR = "zona-hampir";
    private static final double AMBANG_HAMPIR_PENUH = 0.8;
    private static final double TONASE_MINIMAL_UI = 0.1;

    private static final String OPSI_AREA = "Info Area Parkir";
    private static final String OPSI_CUCI = "Cuci Kendaraan";
    private static final String OPSI_PERIKSA = "Periksa Kendaraan";
    private static final List<String> DAFTAR_KEPERLUAN =
            List.of("Kuliah", "Kerja / Dinas", "Tamu / Kunjungan", "Lainnya");

    // ===== Model (disuntikkan dari bootstrapper) =====
    private Parkiran parkiran;
    private Runnable aksiLogout;

    // ===== Referensi View: nama WAJIB sama dengan fx:id di DashboardView.fxml =====
    @FXML private Label lblPetugas;
    @FXML private ToggleButton tbTema;
    @FXML private TabPane tpUtama;
    @FXML private Tab tabData;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbMobil;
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

    @FXML private TextField tfCari;
    @FXML private ListView<Kendaraan> lvKendaraan;
    @FXML private Label lblJumlah;

    @FXML private TextField tfPlatMember;
    @FXML private TextField tfNamaMember;
    @FXML private TextField tfEmailMember;
    @FXML private Label lblErrPlatMember;
    @FXML private Label lblErrNamaMember;
    @FXML private Label lblErrEmailMember;
    @FXML private TextArea taMember;

    @FXML private TextField tfPlatKeluar;
    @FXML private Label lblErrPlatKeluar;
    @FXML private TextArea taHasil;

    @FXML private Label lblKartuKendaraan;
    @FXML private Label lblKartuMember;
    @FXML private Label lblKartuPendapatan;
    @FXML private ProgressBar pbMobil;
    @FXML private ProgressBar pbMotor;
    @FXML private ProgressBar pbTruk;
    @FXML private Label lblZonaMobil;
    @FXML private Label lblZonaMotor;
    @FXML private Label lblZonaTruk;
    @FXML private PieChart pcPendapatan;

    // ================= INISIALISASI & INJEKSI =================

    /** Dipanggil otomatis oleh FXMLLoader setelah seluruh @FXML selesai disuntikkan. */
    @FXML
    public void initialize() {
        cbKeperluan.getItems().addAll(DAFTAR_KEPERLUAN);
        dpTanggal.setValue(LocalDate.now());
        lvKendaraan.setCellFactory(lv -> new ListCell<Kendaraan>() {
            @Override
            protected void updateItem(Kendaraan k, boolean kosong) {
                super.updateItem(k, kosong);
                setText(kosong || k == null ? null : k.getInfoTeks());
                getStyleClass().remove("monospace");
                getStyleClass().add("monospace");
            }
        });
    }

    /**
     * Dependency Injection: menyuntikkan Model dan callback logout dari bootstrapper.
     *
     * @param parkiran   model yang dibagikan ke seluruh halaman
     * @param petugas    nama petugas yang sedang login
     * @param aksiLogout aksi yang dijalankan saat petugas logout
     */
    public void initData(Parkiran parkiran, String petugas, Runnable aksiLogout) {
        this.parkiran = parkiran;
        this.aksiLogout = aksiLogout;
        lblPetugas.setText("Petugas: " + petugas);
        tfCari.clear();
        segarkanSemua();
        setStatus("Login berhasil. Selamat datang, " + petugas + ".", true);
    }

    /** Fokus ke kolom pencarian (shortcut Ctrl+F dari bootstrapper). */
    public void fokusKePencarian() {
        tpUtama.getSelectionModel().select(tabData);
        tfCari.requestFocus();
        tfCari.selectAll();
        setStatus("Pencarian aktif (Ctrl+F).", true);
    }

    // ================= EVENT HANDLING =================

    // ActionEvent + getSource(): satu handler untuk tiga RadioButton
    @FXML
    private void handleJenisBerubah(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();
        perbaruiLabelKhusus(sumber.getText());
        setStatus("Jenis kendaraan dipilih: " + sumber.getText(), true);
    }

    // ActionEvent + getSource(): dua tombol (Simpan dan Reset) memakai satu handler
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
        boolean formMember = sumber == tfPlatMember || sumber == tfNamaMember || sumber == tfEmailMember;
        if (event.getCode() == KeyCode.ENTER) {
            if (formMember) {
                prosesTambahMember();
            } else if (sumber == tfPlatKeluar) {
                handleProsesKeluar();
            } else {
                prosesTambahKendaraan();
            }
        } else if (event.getCode() == KeyCode.ESCAPE && sumber != tfPlatKeluar) {
            if (formMember) {
                bersihkanFormMember();
            } else {
                resetFormKendaraan();
            }
            setStatus("Form dikosongkan (ESC).", true);
        }
    }

    // KeyEvent + getCharacter() + consume(): kolom jam hanya menerima angka
    @FXML
    private void handleKetikAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && !karakter.matches("\\d")) {
            event.consume();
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

    // MouseEvent: klik ganda = detail, klik kanan = layanan tambahan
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

    // Mode gelap: cukup menambah / menghapus class CSS pada root (View tetap pasif)
    @FXML
    private void handleGantiTema() {
        List<String> kelasRoot = tbTema.getScene().getRoot().getStyleClass();
        if (tbTema.isSelected()) {
            kelasRoot.add(KELAS_GELAP);
            tbTema.setText("Mode Terang");
        } else {
            kelasRoot.remove(KELAS_GELAP);
            tbTema.setText("Mode Gelap");
        }
    }

    // ================= TAB 1: TAMBAH KENDARAAN =================

    // Extract Method: method ini hanya mengatur alur, detailnya didelegasikan
    private void prosesTambahKendaraan() {
        if (!validasiFormKendaraan()) {
            return;
        }
        try {
            Kendaraan k = buatKendaraanDariForm();
            boolean setuju = DialogHelper.konfirmasi("Konfirmasi Simpan",
                    "Parkirkan " + k.getJenis() + " " + k.getPlatNomor() + "?",
                    "Pemilik : " + k.getPemilik() + "\nLama    : " + k.getLamaParkir() + " jam\nTarif   : "
                    + String.format("Rp%,.0f", k.hitungTarif()));
            if (!setuju) {
                setStatus("Penyimpanan dibatalkan oleh pengguna.", false);
                return;
            }
            parkiran.tambahKendaraan(k); // aturan bisnis (duplikat, zona penuh) ditegakkan Model
            String infoMember = daftarkanMemberJikaDicentang(k);
            String ringkasan = k.getJenis() + " " + k.getPlatNomor();
            resetFormKendaraan();
            segarkanSemua();
            DialogHelper.info("Berhasil", ringkasan + " berhasil diparkir." + infoMember);
            setStatus("Sukses: " + ringkasan + " berhasil diparkir.", true);
        } catch (NumberFormatException e) {
            DialogHelper.error("Kesalahan Input", "Kolom angka hanya boleh berisi angka.");
            setStatus("Error: format angka salah.", false);
        } catch (InputTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        }
    }

    // Extract Method: seluruh validasi tampilan (indikator merah) pada form kendaraan
    private boolean validasiFormKendaraan() {
        bersihkanErrorKendaraan();
        boolean valid = true;
        String plat = tfPlat.getText().trim().toUpperCase();
        String pemilik = tfPemilik.getText().trim();

        if (plat.isEmpty()) {
            tandaiError(tfPlat, lblErrPlat, "Plat nomor wajib diisi.");
            valid = false;
        } else if (!plat.matches(Kendaraan.POLA_PLAT)) {
            tandaiError(tfPlat, lblErrPlat, "Format plat tidak valid (contoh: BE 1234 AB).");
            valid = false;
        } else if (parkiran.platSudahAda(plat)) {
            tandaiError(tfPlat, lblErrPlat, "Plat " + plat + " sudah terparkir.");
            valid = false;
        }

        if (pemilik.isEmpty()) {
            tandaiError(tfPemilik, lblErrPemilik, "Nama pemilik wajib diisi.");
            valid = false;
        } else if (pemilik.length() < Kendaraan.PANJANG_MINIMAL_NAMA) {
            tandaiError(tfPemilik, lblErrPemilik, "Nama pemilik minimal " + Kendaraan.PANJANG_MINIMAL_NAMA + " karakter.");
            valid = false;
        } else if (!pemilik.matches(Kendaraan.POLA_NAMA)) {
            tandaiError(tfPemilik, lblErrPemilik, "Nama hanya boleh berisi huruf.");
            valid = false;
        }

        valid &= bacaInt(tfJam, lblErrJam, "Lama parkir", Kendaraan.JAM_MINIMAL, Kendaraan.JAM_MAKSIMAL) != null;
        valid &= validasiAtributKhusus();
        valid &= validasiPilihan();

        if (!valid) {
            DialogHelper.peringatan("Validasi Gagal", "Data belum lengkap/benar.\nPeriksa kolom yang bertanda merah.");
            setStatus("Validasi gagal: periksa kolom bertanda merah.", false);
        }
        return valid;
    }

    // Extract Method: atribut khusus bergantung pada jenis kendaraan
    private boolean validasiAtributKhusus() {
        String jenis = getJenisTerpilih();
        if (Kendaraan.JENIS_MOBIL.equals(jenis)) {
            return bacaInt(tfKhusus, lblErrKhusus, "Jumlah pintu", ParkirMobil.PINTU_MINIMAL, ParkirMobil.PINTU_MAKSIMAL) != null;
        }
        if (Kendaraan.JENIS_MOTOR.equals(jenis)) {
            return bacaInt(tfKhusus, lblErrKhusus, "Kapasitas mesin", ParkirMotor.CC_MINIMAL, ParkirMotor.CC_MAKSIMAL) != null;
        }
        return bacaDouble(tfKhusus, lblErrKhusus, "Tonase", TONASE_MINIMAL_UI, ParkirTruk.TONASE_MAKSIMAL) != null;
    }

    // Extract Method: DatePicker, ComboBox, dan TextArea
    private boolean validasiPilihan() {
        boolean valid = true;
        LocalDate tanggal = dpTanggal.getValue();
        if (tanggal == null) {
            tandaiError(dpTanggal, lblErrTanggal, "Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            tandaiError(dpTanggal, lblErrTanggal, "Tanggal masuk tidak boleh di masa depan.");
            valid = false;
        }
        if (cbKeperluan.getValue() == null) {
            tandaiError(cbKeperluan, lblErrKeperluan, "Keperluan wajib dipilih.");
            valid = false;
        }
        int panjang = taCatatan.getText().trim().length();
        if (panjang > Kendaraan.PANJANG_CATATAN_MAKSIMAL) {
            tandaiError(taCatatan, lblErrCatatan, "Catatan maksimal " + Kendaraan.PANJANG_CATATAN_MAKSIMAL
                    + " karakter (sekarang " + panjang + ").");
            valid = false;
        }
        return valid;
    }

    // Extract Method: membangun objek Model dari isi form (form sudah tervalidasi)
    private Kendaraan buatKendaraanDariForm() throws InputTidakValidException {
        String jenis = getJenisTerpilih();
        String plat = tfPlat.getText().trim();
        String pemilik = tfPemilik.getText().trim();
        int jam = Integer.parseInt(tfJam.getText().trim());
        String khusus = tfKhusus.getText().trim().replace(',', '.');

        Kendaraan k;
        if (Kendaraan.JENIS_MOBIL.equals(jenis)) {
            k = new ParkirMobil(plat, pemilik, jam, Integer.parseInt(khusus));
        } else if (Kendaraan.JENIS_MOTOR.equals(jenis)) {
            k = new ParkirMotor(plat, pemilik, jam, Integer.parseInt(khusus));
        } else {
            k = new ParkirTruk(plat, pemilik, jam, Double.parseDouble(khusus));
        }
        k.setTanggalMasuk(dpTanggal.getValue());
        k.setKeperluan(cbKeperluan.getValue());
        k.setCatatan(taCatatan.getText());
        return k;
    }

    // Extract Method: CheckBox member
    private String daftarkanMemberJikaDicentang(Kendaraan k) throws InputTidakValidException {
        if (!chkMember.isSelected()) {
            return "";
        }
        if (parkiran.cariMember(k.getPlatNomor()) != null) {
            return "\nPlat sudah terdaftar sebagai member sebelumnya.";
        }
        parkiran.tambahMember(new Member(k.getPlatNomor(), k.getPemilik()));
        return "\nPlat juga terdaftar sebagai member.";
    }

    // Helper validasi: bilangan bulat (presence, tipe, rentang). Mengembalikan null jika gagal.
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

    // ================= TAB 2: DATA KENDARAAN =================

    // TextInputDialog + Optional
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
                k.setLamaParkir(Integer.parseInt(teks.trim())); // rentang divalidasi oleh Model
                segarkanSemua();
                DialogHelper.info("Berhasil", "Lama parkir " + k.getPlatNomor() + " diubah menjadi " + k.getLamaParkir() + " jam.");
                setStatus("Lama parkir " + k.getPlatNomor() + " diperbarui.", true);
            } catch (NumberFormatException e) {
                DialogHelper.error("Kesalahan Input", "Lama parkir harus berupa angka bulat.");
            } catch (InputTidakValidException e) {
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
        if (!setuju) {
            setStatus("Penghapusan dibatalkan.", false);
            return;
        }
        parkiran.hapusKendaraan(k);
        segarkanSemua();
        DialogHelper.info("Terhapus", "Data kendaraan " + k.getPlatNomor() + " telah dihapus.");
        setStatus("Kendaraan " + k.getPlatNomor() + " dihapus.", true);
    }

    // ChoiceDialog + Optional; teks layanan kini berasal dari Model (tanpa menangkap System.out)
    @FXML
    private void handleLayanan() {
        Kendaraan k = lvKendaraan.getSelectionModel().getSelectedItem();
        if (k == null) {
            DialogHelper.peringatan("Belum Memilih", "Pilih satu kendaraan pada daftar terlebih dahulu.");
            return;
        }
        List<String> opsi = List.of(OPSI_AREA, OPSI_CUCI, OPSI_PERIKSA);
        Optional<String> pilihan = DialogHelper.pilih("Layanan Tambahan",
                k.getJenis() + " - " + k.getPlatNomor(), "Pilih layanan:", OPSI_AREA, opsi);
        if (pilihan.isEmpty()) {
            setStatus("Pemilihan layanan dibatalkan.", false);
            return;
        }
        tampilkanLayanan(k, pilihan.get());
    }

    // Extract Method: instanceof terhadap interface kontrak
    private void tampilkanLayanan(Kendaraan k, String layanan) {
        if (OPSI_AREA.equals(layanan)) {
            DialogHelper.info(layanan, k.infoAreaParkir());
        } else if (OPSI_CUCI.equals(layanan)) {
            if (k instanceof DapatDicuci) {
                DialogHelper.info(layanan, ((DapatDicuci) k).cuciKendaraan());
            } else {
                DialogHelper.peringatan(layanan, k.getJenis() + " ini tidak menyediakan layanan cuci.");
            }
        } else if (k instanceof DapatDiperiksa) {
            DialogHelper.info(layanan, ((DapatDiperiksa) k).periksaKendaraan());
        } else {
            DialogHelper.peringatan(layanan, k.getJenis() + " ini tidak memerlukan pemeriksaan khusus.");
        }
    }

    // ================= TAB 3: MEMBER =================

    @FXML
    private void handleTambahMember() {
        prosesTambahMember();
    }

    private void prosesTambahMember() {
        if (!validasiFormMember()) {
            return;
        }
        String plat = tfPlatMember.getText().trim();
        String nama = tfNamaMember.getText().trim();
        try {
            parkiran.tambahMember(new Member(plat, nama, tfEmailMember.getText().trim()));
            bersihkanFormMember();
            segarkanSemua();
            DialogHelper.info("Berhasil", "Member " + nama + " (" + plat.toUpperCase() + ") berhasil didaftarkan.");
            setStatus("Member " + nama + " ditambahkan.", true);
        } catch (InputTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());
            setStatus("Error: " + e.getMessage(), false);
        }
    }

    // Extract Method: validasi tampilan form member
    private boolean validasiFormMember() {
        bersihkanErrorMember();
        boolean valid = true;
        String plat = tfPlatMember.getText().trim().toUpperCase();
        String nama = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();

        if (plat.isEmpty()) {
            tandaiError(tfPlatMember, lblErrPlatMember, "Plat nomor wajib diisi.");
            valid = false;
        } else if (!plat.matches(Kendaraan.POLA_PLAT)) {
            tandaiError(tfPlatMember, lblErrPlatMember, "Format plat tidak valid.");
            valid = false;
        } else if (parkiran.cariMember(plat) != null) {
            tandaiError(tfPlatMember, lblErrPlatMember, "Plat sudah terdaftar sebagai member.");
            valid = false;
        }
        if (nama.isEmpty()) {
            tandaiError(tfNamaMember, lblErrNamaMember, "Nama member wajib diisi.");
            valid = false;
        } else if (nama.length() < Member.PANJANG_MINIMAL_NAMA) {
            tandaiError(tfNamaMember, lblErrNamaMember, "Nama minimal " + Member.PANJANG_MINIMAL_NAMA + " karakter.");
            valid = false;
        }
        if (email.isEmpty()) {
            tandaiError(tfEmailMember, lblErrEmailMember, "Email wajib diisi.");
            valid = false;
        } else if (!email.matches(Member.POLA_EMAIL)) {
            tandaiError(tfEmailMember, lblErrEmailMember, "Format email tidak valid.");
            valid = false;
        }
        if (!valid) {
            DialogHelper.peringatan("Validasi Gagal", "Data member belum lengkap/benar.");
            setStatus("Validasi member gagal.", false);
        }
        return valid;
    }

    // ================= TAB 4: TRANSAKSI, LOG, FILE =================

    @FXML
    private void handleProsesKeluar() {
        lblErrPlatKeluar.setText("");
        tfPlatKeluar.getStyleClass().remove(KELAS_ERROR);
        String plat = tfPlatKeluar.getText().trim();
        if (plat.isEmpty()) {
            tandaiError(tfPlatKeluar, lblErrPlatKeluar, "Plat nomor wajib diisi.");
            return;
        }
        try {
            Kendaraan k = parkiran.cariKendaraan(plat);
            Member m = parkiran.cariMember(plat);
            boolean setuju = DialogHelper.konfirmasi("Konfirmasi Transaksi",
                    "Proses keluar " + k.getJenis() + " " + k.getPlatNomor() + "?",
                    (m != null ? "Status: member a.n. " + m.getNama() : "Status: non-member"));
            if (!setuju) {
                setStatus("Transaksi dibatalkan.", false);
                return;
            }
            taHasil.setText(parkiran.prosesKeluar(plat)); // tarif, struk, dan log diurus Model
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
        } catch (IOException e) {
            DialogHelper.error("Gagal Mencatat Log", "Gagal menulis log transaksi: " + e.getMessage());
            setStatus("Error I/O: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleLihatLog() {
        try {
            taHasil.setText(parkiran.bacaLogTransaksi());
            setStatus("Menampilkan isi " + parkiran.getFileLog() + ".", true);
        } catch (IOException e) {
            DialogHelper.error("Gagal Membaca Log", e.getMessage());
            setStatus("Error I/O: " + e.getMessage(), false);
        }
    }

    /** Menyimpan data ke berkas (juga dipanggil oleh shortcut Ctrl+S). */
    @FXML
    public void handleSimpanData() {
        try {
            parkiran.simpanDataKeFile();
            DialogHelper.info("Data Tersimpan", "Data disimpan ke " + parkiran.getFileData() + ".");
            setStatus("Data disimpan (Serialization).", true);
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Terjadi kesalahan saat menulis berkas: " + e.getMessage());
            setStatus("Error I/O: " + e.getMessage(), false);
        }
    }

    @FXML
    private void handleMuatData() {
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Muat Data", "Timpa data yang sedang tampil?",
                "Perubahan yang belum disimpan akan hilang.");
        if (!setuju) {
            setStatus("Muat data dibatalkan.", false);
            return;
        }
        try {
            if (parkiran.muatDataDariFile()) {
                segarkanSemua();
                DialogHelper.info("Berhasil", "Data dimuat dari " + parkiran.getFileData() + ".");
                setStatus("Data dimuat (Deserialization).", true);
            } else {
                DialogHelper.peringatan("Berkas Belum Ada", "File " + parkiran.getFileData() + " belum dibuat. Simpan data terlebih dahulu.");
                setStatus("Berkas data belum ada.", false);
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.error("Gagal Memuat", "Berkas rusak atau tidak kompatibel: " + e.getMessage());
            setStatus("Error: gagal memuat data.", false);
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

    // ================= SINKRONISASI VIEW DENGAN MODEL =================

    private void segarkanSemua() {
        segarkanDaftar();
        taMember.setText(buatTeksMember());
        segarkanStatistik();
        lblStatistik.setText(parkiran.getNama() + "  |  Kendaraan " + parkiran.getJumlahKendaraan()
                + "  |  Member " + parkiran.getJumlahMember());
    }

    private void segarkanDaftar() {
        List<Kendaraan> hasil = parkiran.cariKendaraanList(tfCari.getText());
        lvKendaraan.getItems().setAll(hasil);
        lblJumlah.setText(hasil.size() + " kendaraan");
    }

    private String buatTeksMember() {
        List<Member> daftar = parkiran.getDaftarMember();
        if (daftar.isEmpty()) {
            return "Belum ada member terdaftar.";
        }
        StringBuilder sb = new StringBuilder("Jumlah member: " + daftar.size() + "\n");
        int no = 1;
        for (Member m : daftar) {
            sb.append(no++).append(". ").append(m.getInfoTeks()).append("\n");
        }
        return sb.toString();
    }

    private void segarkanStatistik() {
        lblKartuKendaraan.setText(String.valueOf(parkiran.getJumlahKendaraan()));
        lblKartuMember.setText(String.valueOf(parkiran.getJumlahMember()));
        lblKartuPendapatan.setText(String.format("Rp%,.0f", parkiran.getTotalPendapatan()));
        perbaruiZona(Kendaraan.JENIS_MOBIL, pbMobil, lblZonaMobil);
        perbaruiZona(Kendaraan.JENIS_MOTOR, pbMotor, lblZonaMotor);
        perbaruiZona(Kendaraan.JENIS_TRUK, pbTruk, lblZonaTruk);

        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        parkiran.getPendapatanPerJenis().forEach((jenis, nilai) -> {
            if (nilai > 0) {
                data.add(new PieChart.Data(jenis + " (" + String.format("Rp%,.0f", nilai) + ")", nilai));
            }
        });
        pcPendapatan.setData(data);
    }

    private void perbaruiZona(String jenis, ProgressBar bar, Label label) {
        double okupansi = parkiran.getOkupansi(jenis);
        bar.setProgress(okupansi);
        bar.getStyleClass().removeAll(KELAS_ZONA_PENUH, KELAS_ZONA_HAMPIR);
        if (okupansi >= 1.0) {
            bar.getStyleClass().add(KELAS_ZONA_PENUH);
        } else if (okupansi >= AMBANG_HAMPIR_PENUH) {
            bar.getStyleClass().add(KELAS_ZONA_HAMPIR);
        }
        label.setText(parkiran.getJumlahTerisi(jenis) + " / " + parkiran.getKapasitas(jenis) + " slot ("
                + Math.round(okupansi * 100) + "%)");
    }

    // ================= METHOD PEMBANTU TAMPILAN =================

    private String getJenisTerpilih() {
        RadioButton terpilih = (RadioButton) tgJenis.getSelectedToggle();
        return (terpilih == null) ? Kendaraan.JENIS_MOBIL : terpilih.getText();
    }

    private void perbaruiLabelKhusus(String jenis) {
        if (Kendaraan.JENIS_MOBIL.equals(jenis)) {
            lblKhusus.setText("Jumlah Pintu:");
            tfKhusus.setPromptText(ParkirMobil.PINTU_MINIMAL + " - " + ParkirMobil.PINTU_MAKSIMAL);
        } else if (Kendaraan.JENIS_MOTOR.equals(jenis)) {
            lblKhusus.setText("Kapasitas (cc):");
            tfKhusus.setPromptText(ParkirMotor.CC_MINIMAL + " - " + ParkirMotor.CC_MAKSIMAL);
        } else {
            lblKhusus.setText("Tonase (ton):");
            tfKhusus.setPromptText("contoh: 8.5");
        }
        tfKhusus.clear();
        lblErrKhusus.setText("");
        tfKhusus.getStyleClass().remove(KELAS_ERROR);
    }

    private void tandaiError(Control komponen, Label labelError, String pesan) {
        if (!komponen.getStyleClass().contains(KELAS_ERROR)) {
            komponen.getStyleClass().add(KELAS_ERROR);
        }
        labelError.setText(pesan);
    }

    private void bersihkanErrorKendaraan() {
        Control[] kontrol = {tfPlat, tfPemilik, tfJam, tfKhusus, dpTanggal, cbKeperluan, taCatatan};
        Label[] label = {lblErrPlat, lblErrPemilik, lblErrJam, lblErrKhusus, lblErrTanggal, lblErrKeperluan, lblErrCatatan};
        for (Control c : kontrol) c.getStyleClass().remove(KELAS_ERROR);
        for (Label l : label) l.setText("");
    }

    private void bersihkanErrorMember() {
        Control[] kontrol = {tfPlatMember, tfNamaMember, tfEmailMember};
        Label[] label = {lblErrPlatMember, lblErrNamaMember, lblErrEmailMember};
        for (Control c : kontrol) c.getStyleClass().remove(KELAS_ERROR);
        for (Label l : label) l.setText("");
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
        perbaruiLabelKhusus(Kendaraan.JENIS_MOBIL);
    }

    private void bersihkanFormMember() {
        bersihkanErrorMember();
        tfPlatMember.clear();
        tfNamaMember.clear();
        tfEmailMember.clear();
    }

    private void setStatus(String pesan, boolean sukses) {
        lblStatus.getStyleClass().removeAll(KELAS_STATUS_OK, KELAS_STATUS_ERROR);
        lblStatus.getStyleClass().add(sukses ? KELAS_STATUS_OK : KELAS_STATUS_ERROR);
        lblStatus.setText(pesan);
    }
}
