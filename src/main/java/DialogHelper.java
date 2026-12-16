package com.mycompany.smartparkingg;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

// Utilitas bersama: dipakai oleh kode Java murni (SmartParkingGUI) dan Controller FXML
public class DialogHelper {

    // Method dasar agar pembuatan Alert tidak diulang-ulang
    private static Alert buatAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header); // null = tanpa sub-judul
        alert.setContentText(pesan);
        return alert;
    }

    // 1. AlertType.INFORMATION
    public static void info(String judul, String pesan) {
        buatAlert(AlertType.INFORMATION, judul, null, pesan).showAndWait();
    }

    // 2. AlertType.WARNING
    public static void peringatan(String judul, String pesan) {
        buatAlert(AlertType.WARNING, judul, null, pesan).showAndWait();
    }

    // 3. AlertType.ERROR
    public static void error(String judul, String pesan) {
        buatAlert(AlertType.ERROR, judul, null, pesan).showAndWait();
    }

    // 4. AlertType.CONFIRMATION + Optional<ButtonType>
    // true hanya jika pengguna menekan OK (Cancel atau tombol X = false)
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Alert alert = buatAlert(AlertType.CONFIRMATION, judul, header, pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // 5. TextInputDialog -> Optional<String> (kosong jika dibatalkan)
    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    // 6. ChoiceDialog<T> -> Optional<T> (kosong jika dibatalkan)
    public static <T> Optional<T> pilih(String judul, String header, String label,
                                        T pilihanAwal, List<T> daftarPilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(pilihanAwal, daftarPilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}