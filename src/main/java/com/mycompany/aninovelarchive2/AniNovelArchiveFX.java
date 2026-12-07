package com.mycompany.aninovelarchive2;

import java.io.IOException;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AniNovelArchiveFX extends Application {

    private static final String STYLE_INFO = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String STYLE_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String BORDER_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5;";

    private ArsipManager arsipManager;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    private TextField tfUsername;
    private PasswordField pfPassword;
    private Label lblInfoLogin;
    private Button btnLogin;
    private Button btnReset;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        arsipManager = new ArsipManager("AniNovel Archive System");
        arsipManager.bukaSistem();
        if (!arsipManager.muatDataDariFile()) {
            Aninovelarchive2.isiDataAwal(arsipManager);
        }

        sceneLogin = buatSceneLogin();

        primaryStage.setTitle("AniNovel Archive - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(340);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.konfirmasi("Konfirmasi Keluar", "Tutup aplikasi?",
                    "Seluruh data akan disimpan otomatis ke data_arsip.dat.");
            if (setuju) {
                arsipManager.simpanDataKeFile();
                System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("ANINOVEL ARCHIVE");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);
        pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);
        lblInfoLogin.setWrapText(true);

        btnLogin = new Button("Masuk");
        String styleLogin = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
        btnLogin.setStyle(styleLogin);
        btnLogin.setPrefWidth(100);
        btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 340);

        btnLogin.setOnAction(this::handleTombolLogin);
        btnReset.setOnAction(this::handleTombolLogin);
        pfPassword.setOnAction(event -> prosesLogin());

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(styleLogin));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                resetFormLogin();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
                event.consume();
            }
        });

        return scene;
    }

    private void handleTombolLogin(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == btnReset) {
            resetFormLogin();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(STYLE_INFO);
        } else {
            prosesLogin();
        }
    }

    private void resetFormLogin() {
        tfUsername.clear();
        pfPassword.clear();
        tfUsername.setStyle("");
        pfPassword.setStyle("");
    }

    private void prosesLogin() {
        tfUsername.setStyle("");
        pfPassword.setStyle("");

        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            if (user.isEmpty()) {
                tfUsername.setStyle(BORDER_ERROR);
            }
            if (pass.isEmpty()) {
                pfPassword.setStyle(BORDER_ERROR);
            }
            lblInfoLogin.setText("Username dan password wajib diisi!");
            lblInfoLogin.setStyle(STYLE_ERROR);
            DialogHelper.warning("Validasi Gagal", "Username dan password tidak boleh kosong.");
            return;
        }

        if (pass.length() < 4) {
            pfPassword.setStyle(BORDER_ERROR);
            lblInfoLogin.setText("Password minimal 4 karakter.");
            lblInfoLogin.setStyle(STYLE_ERROR);
            return;
        }

        if (!(user.equalsIgnoreCase("admin") && pass.equals("1234"))) {
            tfUsername.setStyle(BORDER_ERROR);
            pfPassword.setStyle(BORDER_ERROR);
            lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
            lblInfoLogin.setStyle(STYLE_ERROR);
            DialogHelper.error("Login Gagal", "Username atau password salah.");
            return;
        }

        if (sceneDashboard == null && !muatDashboardFXML()) {
            return;
        }
        dashboardController.inisialisasi(arsipManager, user, this::kembaliKeLogin);

        resetFormLogin();
        lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);

        primaryStage.setTitle("AniNovel Archive - Dashboard Utama");
        primaryStage.setScene(sceneDashboard);
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(960);
        primaryStage.setMinHeight(660);
        primaryStage.centerOnScreen();
    }

    private boolean muatDashboardFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent root = loader.load();
            dashboardController = loader.getController();
            sceneDashboard = new Scene(root, 1000, 680);
            return true;
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            DialogHelper.error("Gagal Memuat Tampilan",
                    "File DashboardView.fxml gagal dimuat.\n"
                    + "Pastikan file berada di src/main/resources/com/mycompany/aninovelarchive2/\n\n"
                    + "Detail: " + e.getMessage());
            return false;
        }
    }

    private void kembaliKeLogin() {
        primaryStage.setTitle("AniNovel Archive - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(340);
        primaryStage.setWidth(420);
        primaryStage.setHeight(360);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
