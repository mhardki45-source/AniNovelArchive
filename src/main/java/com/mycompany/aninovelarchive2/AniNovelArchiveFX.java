package com.mycompany.aninovelarchive2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class AniNovelArchiveFX extends Application {

    private ArsipManager arsipManager;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKoleksi;
    private TextField tfCari;

    private static final String STYLE_INFO = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String STYLE_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        arsipManager = new ArsipManager("AniNovel Archive System");
        arsipManager.bukaSistem();
        if (!arsipManager.muatDataDariFile()) {
            Aninovelarchive2.isiDataAwal(arsipManager);
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("AniNovel Archive - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            arsipManager.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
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

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(STYLE_INFO);

        Button btnLogin = new Button("Masuk");
        String styleLogin = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
        btnLogin.setStyle(styleLogin);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 320);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("AniNovel Archive - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(900);
                primaryStage.setMinHeight(620);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(STYLE_INFO);
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle(STYLE_ERROR);
            }
        };

        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(STYLE_INFO);
        });

        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(styleLogin));

        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("ANINOVEL ARCHIVE - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);
        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);
        Button btnLihatAnggota = new Button("Lihat Semua Anggota");
        btnLihatAnggota.setMaxWidth(Double.MAX_VALUE);

        Label lblAnggotaBaru = new Label("Tambah Anggota:");
        lblAnggotaBaru.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f; -fx-font-size: 12px;");
        TextField tfNpmBaru = new TextField();
        tfNpmBaru.setPromptText("NPM");
        TextField tfNamaBaru = new TextField();
        tfNamaBaru.setPromptText("Nama anggota");
        Button btnTambahAnggota = new Button("Tambah Anggota");
        btnTambahAnggota.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar koleksi untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, btnLihatAnggota,
                new Separator(), lblAnggotaBaru, tfNpmBaru, tfNamaBaru, btnTambahAnggota, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Koleksi Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridKoleksi = new GridPane();
        gridKoleksi.setHgap(10);
        gridKoleksi.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Anime", "Light Novel");
        cbJenis.setValue("Anime");
        cbJenis.setPrefWidth(220);

        TextField tfJudul = new TextField();
        tfJudul.setPromptText("Contoh: Frieren");
        tfJudul.setPrefWidth(220);
        TextField tfGenre = new TextField();
        tfGenre.setPromptText("Contoh: Fantasy");
        TextField tfTahun = new TextField();
        tfTahun.setPromptText("Contoh: 2023");

        Label lblAngka = new Label("Jumlah Episode:");
        TextField tfAngka = new TextField();
        tfAngka.setPromptText("Contoh: 28");
        Label lblTeks = new Label("Nama Studio:");
        TextField tfTeks = new TextField();
        tfTeks.setPromptText("Contoh: Madhouse");

        Button btnTambah = new Button("Tambah Koleksi");
        String styleTambah = "-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;";
        btnTambah.setStyle(styleTambah);

        gridKoleksi.add(new Label("Jenis Koleksi:"), 0, 0);
        gridKoleksi.add(cbJenis, 1, 0);
        gridKoleksi.add(new Label("Judul:"), 0, 1);
        gridKoleksi.add(tfJudul, 1, 1);
        gridKoleksi.add(new Label("Genre:"), 0, 2);
        gridKoleksi.add(tfGenre, 1, 2);
        gridKoleksi.add(new Label("Tahun Rilis:"), 0, 3);
        gridKoleksi.add(tfTahun, 1, 3);
        gridKoleksi.add(lblAngka, 0, 4);
        gridKoleksi.add(tfAngka, 1, 4);
        gridKoleksi.add(lblTeks, 0, 5);
        gridKoleksi.add(tfTeks, 1, 5);
        gridKoleksi.add(btnTambah, 1, 6);

        Label lblAksi = new Label("Beri Rating & Peminjaman (isi nomor koleksi sesuai daftar)");
        lblAksi.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        TextField tfNoRating = new TextField();
        tfNoRating.setPromptText("No. koleksi");
        tfNoRating.setPrefWidth(95);
        TextField tfNilai = new TextField();
        tfNilai.setPromptText("Rating 1-10");
        tfNilai.setPrefWidth(95);
        Button btnRating = new Button("Beri Rating");
        HBox barRating = new HBox(10, new Label("Rating:"), tfNoRating, tfNilai, btnRating);
        barRating.setAlignment(Pos.CENTER_LEFT);

        TextField tfNpmPinjam = new TextField();
        tfNpmPinjam.setPromptText("NPM peminjam");
        tfNpmPinjam.setPrefWidth(130);
        TextField tfNoPinjam = new TextField();
        tfNoPinjam.setPromptText("No. koleksi");
        tfNoPinjam.setPrefWidth(95);
        Button btnPinjam = new Button("Pinjam");
        HBox barPinjam = new HBox(10, new Label("Pinjam:"), tfNpmPinjam, tfNoPinjam, btnPinjam);
        barPinjam.setAlignment(Pos.CENTER_LEFT);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik judul / genre untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Koleksi:"), tfCari);

        taDaftarKoleksi = new TextArea();
        taDaftarKoleksi.setEditable(false);
        taDaftarKoleksi.setPrefRowCount(9);
        taDaftarKoleksi.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKoleksi, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridKoleksi, lblAksi, barRating, barPinjam,
                barCari, taDaftarKoleksi);

        ScrollPane scrollUtama = new ScrollPane(kontenUtama);
        scrollUtama.setFitToWidth(true);
        scrollUtama.setFitToHeight(true);
        rootDashboard.setCenter(scrollUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(event -> {
            if ("Anime".equals(cbJenis.getValue())) {
                lblAngka.setText("Jumlah Episode:");
                tfAngka.setPromptText("Contoh: 28");
                lblTeks.setText("Nama Studio:");
                tfTeks.setPromptText("Contoh: Madhouse");
            } else {
                lblAngka.setText("Jumlah Volume:");
                tfAngka.setPromptText("Contoh: 35");
                lblTeks.setText("Nama Penulis:");
                tfTeks.setPromptText("Contoh: Tappei Nagatsuki");
            }
        });

        btnTambah.setOnAction(event -> {
            try {
                String jenis = cbJenis.getValue();
                String judul = tfJudul.getText().trim();
                String genre = tfGenre.getText().trim();
                String teks = tfTeks.getText().trim();

                if (judul.isEmpty() || genre.isEmpty() || tfTahun.getText().trim().isEmpty()
                        || tfAngka.getText().trim().isEmpty() || teks.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }
                int tahun = Integer.parseInt(tfTahun.getText().trim());
                int angka = Integer.parseInt(tfAngka.getText().trim());

                if ("Anime".equals(jenis)) {
                    arsipManager.tambahKoleksi(new Anime(judul, genre, tahun, angka, teks));
                } else {
                    arsipManager.tambahKoleksi(new LightNovel(judul, genre, tahun, angka, teks));
                }

                tfJudul.clear();
                tfGenre.clear();
                tfTahun.clear();
                tfAngka.clear();
                tfTeks.clear();
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Sukses: Koleksi \"" + judul + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Tahun rilis, episode/volume harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnRating.setOnAction(event -> {
            try {
                int no = Integer.parseInt(tfNoRating.getText().trim());
                double nilai = Double.parseDouble(tfNilai.getText().trim().replace(',', '.'));
                Aninovelarchive2.validasiNomor(no, arsipManager.getJumlahKoleksi());
                Aninovelarchive2.validasiRating(nilai);

                itemKoleksi item = arsipManager.getKoleksiInt(no - 1);
                if (item instanceof DapatDinilai) {
                    ((DapatDinilai) item).beriRating(nilai);
                    TransaksiPeminjaman.catatLog("Rating: " + item.getJudul() + " diberi nilai " + nilai + "/10");
                    perbaruiTampilanKoleksi();
                    lblStatusBar.setText("Rating '" + item.getJudul() + "' diset menjadi " + nilai + "/10.");
                    tfNoRating.clear();
                    tfNilai.clear();
                } else {
                    lblStatusBar.setText("Item ini tidak dapat dinilai.");
                }
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Nomor koleksi & rating harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnPinjam.setOnAction(event -> {
            try {
                Anggota anggota = arsipManager.getAnggota(tfNpmPinjam.getText().trim());
                if (anggota == null) {
                    lblStatusBar.setText("Gagal: Anggota dengan NPM tersebut belum terdaftar!");
                    return;
                }
                int no = Integer.parseInt(tfNoPinjam.getText().trim());
                Aninovelarchive2.validasiNomor(no, arsipManager.getJumlahKoleksi());
                itemKoleksi item = arsipManager.getKoleksiInt(no - 1);

                if (!(item instanceof DapatDipinjam)) {
                    lblStatusBar.setText("Item ini tidak mendukung peminjaman (hanya Light Novel).");
                } else if (item instanceof LightNovel && ((LightNovel) item).getPeminjam() != null) {
                    lblStatusBar.setText("'" + item.getJudul() + "' sedang dipinjam oleh "
                            + ((LightNovel) item).getPeminjam() + ".");
                } else {
                    TransaksiPeminjaman.prosesPinjam(anggota, item);
                    perbaruiTampilanKoleksi();
                    lblStatusBar.setText("'" + item.getJudul() + "' berhasil dipinjam oleh " + anggota.getNama() + ".");
                    tfNpmPinjam.clear();
                    tfNoPinjam.clear();
                }
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Nomor koleksi harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        btnTambahAnggota.setOnAction(event -> {
            String npm = tfNpmBaru.getText().trim();
            String nama = tfNamaBaru.getText().trim();
            if (npm.isEmpty() || nama.isEmpty()) {
                lblStatusBar.setText("Gagal: NPM dan nama anggota wajib diisi!");
                return;
            }
            arsipManager.tambahAnggota(new Anggota(npm, nama));
            tfNpmBaru.clear();
            tfNamaBaru.clear();
            perbaruiTampilanKoleksi();
            lblStatusBar.setText("Anggota " + nama + " (" + npm + ") berhasil ditambahkan.");
        });

        btnLihatAnggota.setOnAction(event -> {
            taDaftarKoleksi.setText(arsipManager.getSemuaAnggotaTeks());
            lblStatusBar.setText("Menampilkan daftar anggota. Klik 'Muat Ulang Daftar' untuk kembali ke koleksi.");
        });

        btnSimpanFile.setOnAction(event -> {
            arsipManager.simpanDataKeFile();
            TransaksiPeminjaman.catatLog("Data disimpan ke file (Serialization)");
            lblStatusBar.setText("Data koleksi & anggota berhasil disimpan ke data_arsip.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanKoleksi();
            lblStatusBar.setText("Daftar koleksi berhasil dimuat ulang.");
        });

        btnLogout.setOnAction(event -> {
            arsipManager.simpanDataKeFile();
            primaryStage.setTitle("AniNovel Archive - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(340);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarKoleksi.setText(arsipManager.cariKoleksiLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan koleksi baru ke arsip.");
        });
        btnTambah.setOnMouseExited(event -> btnTambah.setStyle(styleTambah));

        taDaftarKoleksi.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKoleksi();
                lblStatusBar.setText("Double-click terdeteksi: Daftar koleksi disegarkan.");
            }
        });

        return new Scene(rootDashboard, 960, 680);
    }

    private void perbaruiTampilanKoleksi() {
        taDaftarKoleksi.setText(arsipManager.getSemuaKoleksiTeks());
        lblStatistik.setText(
                "Sistem: " + arsipManager.getNamaSistem() + "\n"
                + "Total Koleksi : " + arsipManager.getJumlahKoleksi() + "\n"
                + "Total Anggota : " + arsipManager.getJumlahAnggota());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
