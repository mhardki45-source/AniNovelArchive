package com.mycompany.aninovelarchive2;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    private static void tampil(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void info(String judul, String pesan) {
        tampil(AlertType.INFORMATION, judul, null, pesan);
    }

    public static void warning(String judul, String pesan) {
        tampil(AlertType.WARNING, judul, null, pesan);
    }

    public static void error(String judul, String pesan) {
        tampil(AlertType.ERROR, judul, null, pesan);
    }

    public static boolean konfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String header, String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    public static Optional<String> pilih(String judul, String header, String label,
            List<String> pilihan, String pilihanAwal) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(pilihanAwal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}
