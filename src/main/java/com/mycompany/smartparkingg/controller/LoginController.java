package com.mycompany.smartparkingg.controller;

import com.mycompany.smartparkingg.view.DialogHelper;
import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.util.Duration;

/**
 * Controller halaman login (LoginView.fxml). Memvalidasi masukan awal, lalu
 * memberi tahu bootstrapper lewat callback saat login berhasil.
 */
public class LoginController {

    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "admin123";
    private static final int PASSWORD_MINIMAL = 6;
    private static final int BATAS_PERCOBAAN = 3;
    private static final int DETIK_KUNCI = 5;

    private static final String KELAS_ERROR_FIELD = "error-field";
    private static final String KELAS_INFO = "login-info";
    private static final String KELAS_INFO_ERROR = "login-info-error";
    private static final String KELAS_INFO_SHORTCUT = "login-info-shortcut";
    private static final String PESAN_DEFAULT = "Tips: Enter untuk masuk, ESC untuk reset form.";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Button btnLogin;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSuccess;
    private int percobaanGagal = 0;

    /**
     * Mendaftarkan aksi yang dijalankan saat login berhasil (Dependency Injection via callback).
     *
     * @param onLoginSuccess menerima nama petugas yang berhasil login
     */
    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    private void handleLogin() {
        bersihkanError();
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();

        if (!validasiInput(user, pass)) {
            return;
        }
        if (USERNAME_PETUGAS.equals(user) && PASSWORD_PETUGAS.equals(pass)) {
            percobaanGagal = 0;
            kosongkanField(PESAN_DEFAULT, KELAS_INFO);
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            tanganiLoginGagal();
        }
    }

    // Extract Method: validasi presence dan panjang minimal
    private boolean validasiInput(String user, String pass) {
        if (user.isEmpty() || pass.isEmpty()) {
            if (user.isEmpty()) tandaiError(tfUsername);
            if (pass.isEmpty()) tandaiError(pfPassword);
            tampilkanInfo("Username dan password wajib diisi!", KELAS_INFO_ERROR);
            DialogHelper.peringatan("Validasi Gagal", "Username dan password tidak boleh kosong.");
            return false;
        }
        if (pass.length() < PASSWORD_MINIMAL) {
            tandaiError(pfPassword);
            tampilkanInfo("Password minimal " + PASSWORD_MINIMAL + " karakter.", KELAS_INFO_ERROR);
            return false;
        }
        return true;
    }

    // Extract Method: hitung percobaan gagal, kunci sementara jika berlebihan
    private void tanganiLoginGagal() {
        percobaanGagal++;
        pfPassword.clear();
        tandaiError(tfUsername);
        tandaiError(pfPassword);
        tampilkanInfo("Login gagal (percobaan ke-" + percobaanGagal + ").", KELAS_INFO_ERROR);
        DialogHelper.error("Login Gagal", "Username atau password salah.");
        if (percobaanGagal >= BATAS_PERCOBAAN) {
            kunciSementara();
        }
    }

    // Fitur keamanan: tombol dikunci beberapa detik setelah 3 kali gagal
    private void kunciSementara() {
        btnLogin.setDisable(true);
        tampilkanInfo("Terlalu banyak percobaan. Coba lagi dalam " + DETIK_KUNCI + " detik.", KELAS_INFO_ERROR);
        PauseTransition jeda = new PauseTransition(Duration.seconds(DETIK_KUNCI));
        jeda.setOnFinished(event -> {
            btnLogin.setDisable(false);
            percobaanGagal = 0;
            tampilkanInfo(PESAN_DEFAULT, KELAS_INFO);
        });
        jeda.play();
    }

    @FXML
    private void handleReset() {
        kosongkanField("Form login telah dibersihkan.", KELAS_INFO);
    }

    // KeyEvent + getCode(): Enter di kolom username memindahkan fokus ke password
    @FXML
    private void handleEnterUsername(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            pfPassword.requestFocus();
            event.consume();
        }
    }

    // KeyEvent pada root (event bubbling): ESC mereset form dari komponen mana pun
    @FXML
    private void handleKeyRoot(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            kosongkanField("Shortcut [ESC] ditekan: form direset.", KELAS_INFO_SHORTCUT);
            event.consume();
        }
    }

    private void tandaiError(TextField field) {
        if (!field.getStyleClass().contains(KELAS_ERROR_FIELD)) {
            field.getStyleClass().add(KELAS_ERROR_FIELD);
        }
    }

    private void bersihkanError() {
        tfUsername.getStyleClass().remove(KELAS_ERROR_FIELD);
        pfPassword.getStyleClass().remove(KELAS_ERROR_FIELD);
    }

    private void kosongkanField(String pesan, String kelasInfo) {
        bersihkanError();
        tfUsername.clear();
        pfPassword.clear();
        tampilkanInfo(pesan, kelasInfo);
    }

    private void tampilkanInfo(String pesan, String kelasInfo) {
        lblInfoLogin.setText(pesan);
        lblInfoLogin.getStyleClass().removeAll(KELAS_INFO, KELAS_INFO_ERROR, KELAS_INFO_SHORTCUT);
        lblInfoLogin.getStyleClass().add(kelasInfo);
    }
}
