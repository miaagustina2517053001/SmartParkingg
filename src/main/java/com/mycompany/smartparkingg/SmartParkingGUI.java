package com.mycompany.smartparkingg;

import com.mycompany.smartparkingg.controller.DashboardController;
import com.mycompany.smartparkingg.controller.LoginController;
import com.mycompany.smartparkingg.model.Parkiran;
import com.mycompany.smartparkingg.view.DialogHelper;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Bootstrapper aplikasi (Composition Root). Satu-satunya tempat yang membuat Model,
 * memuat View (FXML), dan menyuntikkan Model ke Controller. Tidak berisi logika bisnis.
 */
public class SmartParkingGUI extends Application {

    private static final String NAMA_PARKIRAN = "SmartParking Kampus";
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String PATH_CSS = "/css/tema.css";

    private Parkiran parkiran;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        parkiran = siapkanModel();

        // WindowEvent: konfirmasi sebelum jendela ditutup; event.consume() membatalkan penutupan
        primaryStage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.konfirmasi("Keluar Aplikasi", "Tutup SmartParking?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup.");
            if (setuju) {
                simpanData();
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    // Membuat Model, memuat data lama; jika berkas rusak/tidak kompatibel, pakai data awal
    private Parkiran siapkanModel() {
        Parkiran model = new Parkiran(NAMA_PARKIRAN);
        try {
            if (!model.muatDataDariFile()) {
                model.isiDataAwal();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.peringatan("Data Lama Tidak Terbaca",
                    "Berkas " + model.getFileData() + " tidak dapat dimuat (" + e.getMessage() + ").\n"
                    + "Aplikasi memakai data awal. Hapus berkas lama jika pesan ini terus muncul.");
            model = new Parkiran(NAMA_PARKIRAN);
            model.isiDataAwal();
        }
        return model;
    }

    private void simpanData() {
        try {
            parkiran.simpanDataKeFile();
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Data tidak dapat disimpan: " + e.getMessage());
        }
    }

    // ================= SCENE 1: LOGIN =================
    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(cariResource(PATH_LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            primaryStage.setTitle("SmartParking - Login Petugas");
            primaryStage.setScene(buatScene(root, 420, 330));
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(0);
            primaryStage.setMinHeight(0);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException | RuntimeException e) {
            tanganiGagalMuat(e);
        }
    }

    // ================= SCENE 2: DASHBOARD =================
    private void tampilkanDashboard(String petugas) {
        try {
            FXMLLoader loader = new FXMLLoader(cariResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();                       // bisa melempar LoadException
            DashboardController controller = loader.getController();
            controller.initData(parkiran, petugas, this::kembaliKeLogin); // Dependency Injection

            Scene scene = buatScene(root, 1020, 700);
            // Shortcut keyboard global: Ctrl+S simpan, Ctrl+F cari
            scene.getAccelerators().put(new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData);
            scene.getAccelerators().put(new KeyCodeCombination(KeyCode.F, KeyCombination.CONTROL_DOWN),
                    controller::fokusKePencarian);

            primaryStage.setTitle("SmartParking - Dashboard Utama");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(900);
            primaryStage.setMinHeight(600);
            primaryStage.sizeToScene();
            primaryStage.centerOnScreen();
        } catch (IOException | RuntimeException e) {
            tanganiGagalMuat(e);
        }
    }

    private void kembaliKeLogin() {
        simpanData();
        tampilkanLogin();
    }

    // ================= HELPER =================
    private URL cariResource(String path) throws IOException {
        URL lokasi = getClass().getResource(path);
        if (lokasi == null) {
            throw new IOException("File " + path + " tidak ditemukan.\n"
                    + "Pastikan berada di src/main/resources" + path);
        }
        return lokasi;
    }

    private Scene buatScene(Parent root, double lebar, double tinggi) {
        Scene scene = new Scene(root, lebar, tinggi);
        URL css = getClass().getResource(PATH_CSS);
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        } else {
            System.err.println("Peringatan: " + PATH_CSS + " tidak ditemukan, memakai tema bawaan JavaFX.");
        }
        return scene;
    }

    private void tanganiGagalMuat(Exception e) {
        // IOException termasuk LoadException (XML/path/controller salah); RuntimeException termasuk NPE fx:id
        DialogHelper.error("Gagal Memuat Tampilan", e.getMessage() != null ? e.getMessage() : e.toString());
        e.printStackTrace();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
