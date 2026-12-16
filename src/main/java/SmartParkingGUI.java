package com.mycompany.smartparkingg;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Java Programmatic: Stage, WindowEvent, Scene 1 (Login), dan pemuatan FXML (Scene 2 / Dashboard)
public class SmartParkingGUI extends Application {

    // Model utama dari tahap sebelumnya (tetap dipakai ulang)
    private Parkiran parkiran;

    // Satu Stage, dua Scene
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;               // dimuat dari DashboardView.fxml
    private DashboardController dashboardController;

    // Akun petugas (sederhana, hanya untuk simulasi login)
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private int percobaanGagal = 0;

    // Gaya tombol
    private static final String GAYA_BIRU = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String GAYA_BIRU_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String GAYA_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi objek Parkiran, lalu muat data biner (Deserialization)
        TransaksiParkir.muatCounterDariLog();
        parkiran = new Parkiran("SmartParking Kampus");
        if (!parkiran.muatDataDariFile()) {
            parkiran.isiDataAwal();
        }

        sceneLogin = buatSceneLogin();

        // === PENGATURAN STAGE (WINDOW) ===
        primaryStage.setTitle("SmartParking - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(360);
        primaryStage.centerOnScreen();

        // WindowEvent: konfirmasi sebelum jendela ditutup; event.consume() membatalkan penutupan
        primaryStage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.konfirmasi("Keluar Aplikasi", "Tutup SmartParking?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup.");
            if (setuju) {
                parkiran.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume(); // batalkan penutupan jendela
            }
        });

        primaryStage.show();
    }

    // ================= SCENE 1: HALAMAN LOGIN (Java Programmatic) =================
    private Scene buatSceneLogin() {
        Label lblJudul = new Label("SmartParking Kampus");
        lblJudul.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        Label lblSub = new Label("Login Petugas Parkir");

        TextField tfUser = new TextField();
        tfUser.setPromptText("admin");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("admin123");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setStyle(GAYA_BIRU);
        Label lblPesan = new Label("");
        lblPesan.setStyle("-fx-text-fill: red;");

        GridPane formLogin = new GridPane();
        formLogin.setHgap(10);
        formLogin.setVgap(10);
        formLogin.setAlignment(Pos.CENTER);
        formLogin.add(new Label("Username :"), 0, 0);
        formLogin.add(tfUser, 1, 0);
        formLogin.add(new Label("Password :"), 0, 1);
        formLogin.add(pfPass, 1, 1);

        HBox barisTombol = new HBox(10, btnMasuk);
        barisTombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, lblJudul, lblSub, formLogin, barisTombol, lblPesan);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Runnable prosesLogin = () -> {
            tfUser.setStyle("");
            pfPass.setStyle("");
            lblPesan.setText("");
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();

            // Validasi 1: presence (kolom kosong)
            if (user.isEmpty() || pass.isEmpty()) {
                if (user.isEmpty()) tfUser.setStyle(GAYA_ERROR);
                if (pass.isEmpty()) pfPass.setStyle(GAYA_ERROR);
                lblPesan.setText("Username dan password wajib diisi!");
                DialogHelper.peringatan("Validasi Gagal", "Username dan password tidak boleh kosong.");
                return;
            }
            // Validasi 2: panjang minimal password
            if (pass.length() < 6) {
                pfPass.setStyle(GAYA_ERROR);
                lblPesan.setText("Password minimal 6 karakter.");
                return;
            }
            // Validasi 3: kecocokan akun
            if (USERNAME.equals(user) && PASSWORD.equals(pass)) {
                percobaanGagal = 0;
                pfPass.clear();
                masukDashboard(user);
            } else {
                percobaanGagal++;
                pfPass.clear();
                tfUser.setStyle(GAYA_ERROR);
                pfPass.setStyle(GAYA_ERROR);
                lblPesan.setText("Login gagal (percobaan ke-" + percobaanGagal + ").");
                DialogHelper.error("Login Gagal", "Username atau password salah.");
            }
        };

        // ActionEvent: klik Masuk atau Enter di PasswordField
        btnMasuk.setOnAction(event -> prosesLogin.run());
        pfPass.setOnAction(event -> prosesLogin.run());

        // KeyEvent: Enter di kolom username memindahkan fokus ke password
        tfUser.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                pfPass.requestFocus();
                event.consume();
            }
        });

        // MouseEvent: efek hover pada tombol
        btnMasuk.setOnMouseEntered(event -> btnMasuk.setStyle(GAYA_BIRU_HOVER));
        btnMasuk.setOnMouseExited(event -> btnMasuk.setStyle(GAYA_BIRU));

        return new Scene(root, 420, 360);
    }

    // ================= SCENE 2: MEMUAT FXML (dibungkus Error Handling) =================
    private void masukDashboard(String petugas) {
        try {
            if (sceneDashboard == null) {
                URL lokasi = getClass().getResource("DashboardView.fxml");
                if (lokasi == null) {
                    throw new IOException("File DashboardView.fxml tidak ditemukan.\n"
                            + "Pastikan berada di src/main/resources/com/mycompany/smartparkingg/");
                }
                FXMLLoader loader = new FXMLLoader(lokasi);
                Parent rootDashboard = loader.load();          // bisa melempar LoadException
                dashboardController = loader.getController();
                sceneDashboard = new Scene(rootDashboard, 1000, 680);
            }
            dashboardController.setData(parkiran, petugas, this::kembaliKeLogin);

            primaryStage.setTitle("SmartParking - Dashboard Utama");
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            // Termasuk javafx.fxml.LoadException (path salah, XML salah, nama controller salah)
            DialogHelper.error("Gagal Memuat Tampilan", e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            // Termasuk NullPointerException (fx:id tidak cocok dengan variabel @FXML)
            DialogHelper.error("Kesalahan Sistem", "Dashboard gagal dibuka: " + e);
            e.printStackTrace();
        }
    }

    private void kembaliKeLogin() {
        parkiran.simpanDataKeFile(); // simpan dulu sebelum kembali ke login
        primaryStage.setTitle("SmartParking - Login Petugas");
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(360);
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}