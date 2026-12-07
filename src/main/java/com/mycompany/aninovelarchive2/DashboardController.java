package com.mycompany.aninovelarchive2;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private static final String STYLE_ERROR = "-fx-border-color: #dc2626; -fx-border-width: 1.5;";

    @FXML private Label lblPetugas, lblStatus, lblJumlah, lblAngka, lblTeks, lblErrorForm;
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbAnime, rbNovel;
    @FXML private TextField tfJudul, tfTahun, tfAngka, tfTeks, tfCari;
    @FXML private ComboBox<String> cbGenre;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taSinopsis, taLog;
    @FXML private CheckBox chkFavorit;
    @FXML private ListView<itemKoleksi> lvKoleksi;

    @FXML private TextField tfNpm, tfNama, tfEmail;
    @FXML private Label lblErrorNpm, lblErrorNama, lblErrorEmail;
    @FXML private ListView<Anggota> lvAnggota;

    @FXML private ComboBox<Anggota> cbAnggota;
    @FXML private ComboBox<itemKoleksi> cbItemPinjam, cbItemRating;
    @FXML private Label lblErrorPinjam, lblErrorRating;
    @FXML private TextField tfRating;

    private ArsipManager arsipManager;
    private Runnable onLogout;

    @FXML
    public void initialize() {
        cbGenre.getItems().addAll("Fantasy", "Sci-Fi", "Isekai", "Action", "Romance",
                "Slice of Life", "Drama", "Comedy", "Mystery");

        dpTanggal.setValue(LocalDate.now());
        dpTanggal.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate tgl, boolean kosong) {
                super.updateItem(tgl, kosong);
                setDisable(kosong || tgl.isAfter(LocalDate.now()));
            }
        });

        lvKoleksi.setCellFactory(lv -> new ListCell<itemKoleksi>() {
            @Override
            protected void updateItem(itemKoleksi k, boolean kosong) {
                super.updateItem(k, kosong);
                setText(kosong || k == null ? null : k.getInfoTeks());
            }
        });
    }

    public void inisialisasi(ArsipManager manager, String petugas, Runnable onLogout) {
        this.arsipManager = manager;
        this.onLogout = onLogout;
        lblPetugas.setText("Petugas: " + petugas);
        lblStatus.setText("Berhasil login sebagai " + petugas + ".");
        tfCari.clear();
        refreshSemua();
        handleMuatLog();
    }

    private void refreshSemua() {
        tampilkanKoleksi(arsipManager.cariLive(tfCari.getText()));

        List<itemKoleksi> semua = arsipManager.getDaftarKoleksi();
        cbItemRating.setItems(FXCollections.observableArrayList(semua));
        cbItemPinjam.setItems(FXCollections.observableArrayList(
                semua.stream().filter(k -> k instanceof DapatDipinjam).toList()));

        List<Anggota> anggota = arsipManager.getDaftarAnggota();
        lvAnggota.setItems(FXCollections.observableArrayList(anggota));
        cbAnggota.setItems(FXCollections.observableArrayList(anggota));
    }

    private void tampilkanKoleksi(List<itemKoleksi> data) {
        lvKoleksi.setItems(FXCollections.observableArrayList(data));
        lblJumlah.setText("Menampilkan " + data.size() + " dari "
                + arsipManager.getJumlahKoleksi() + " koleksi | Total anggota: "
                + arsipManager.getJumlahAnggota());
    }

    private void tandaiError(Control kontrol) {
        kontrol.setStyle(STYLE_ERROR);
    }

    private void resetIndikatorForm() {
        for (Control c : new Control[]{tfJudul, cbGenre, tfTahun, tfAngka, tfTeks, dpTanggal}) {
            c.setStyle("");
        }
        lblErrorForm.setText("");
    }

    @FXML
    private void handleGantiJenis(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();
        if (sumber == rbAnime) {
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
        lblStatus.setText("Jenis koleksi dipilih: " + sumber.getText());
    }

    @FXML
    private void handleKeyForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambah();
            event.consume();
            return;
        }
        Object sumber = event.getSource();
        if (sumber instanceof TextField tf && (tf == tfTahun || tf == tfAngka)) {
            String teks = tf.getText().trim();
            tf.setStyle(teks.isEmpty() || teks.matches("\\d+") ? "" : STYLE_ERROR);
        }
    }

    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
        }
        tampilkanKoleksi(arsipManager.cariLive(tfCari.getText()));
        lblStatus.setText("Filter pencarian aktif: \"" + tfCari.getText() + "\"");
    }

    @FXML
    private void handleKeyAnggota(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleTambahAnggota();
            event.consume();
            return;
        }
        if (event.getSource() == tfNpm) {
            String npm = tfNpm.getText().trim();
            tfNpm.setStyle(npm.matches("\\d*") ? "" : STYLE_ERROR);
        }
    }

    @FXML
    private void handleKlikList(MouseEvent event) {
        itemKoleksi dipilih = lvKoleksi.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            return;
        }
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            String tanggal = dipilih.getTanggalDitambahkan() == null
                    ? "-" : dipilih.getTanggalDitambahkan().toString();
            String sinopsis = dipilih.getSinopsis().isEmpty() ? "-" : dipilih.getSinopsis();
            DialogHelper.info("Detail Koleksi",
                    dipilih.getInfoTeks() + "\n\nSinopsis: " + sinopsis
                    + "\nDitambahkan: " + tanggal
                    + "\nFavorit: " + (dipilih.isFavorit() ? "Ya" : "Tidak"));
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatus.setText("Terpilih: " + dipilih.getJudul()
                    + " (gunakan tombol Ubah Judul / Hapus Koleksi).");
        }
    }

    @FXML
    private void handleTambah() {
        resetIndikatorForm();
        try {
            List<String> galat = new ArrayList<>();
            boolean anime = rbAnime.isSelected();
            String judul = tfJudul.getText().trim();
            String genre = cbGenre.getValue();
            String teks = tfTeks.getText().trim();
            LocalDate tanggal = dpTanggal.getValue();

            if (judul.isEmpty()) {
                galat.add("- Judul wajib diisi.");
                tandaiError(tfJudul);
            } else if (arsipManager.judulSudahAda(judul, null)) {
                galat.add("- Judul '" + judul + "' sudah terdaftar (duplikat).");
                tandaiError(tfJudul);
            }
            if (genre == null) {
                galat.add("- Genre belum dipilih.");
                tandaiError(cbGenre);
            }
            if (teks.isEmpty()) {
                galat.add("- " + (anime ? "Nama studio" : "Nama penulis") + " wajib diisi.");
                tandaiError(tfTeks);
            }
            if (tanggal == null) {
                galat.add("- Tanggal ditambahkan belum dipilih.");
                tandaiError(dpTanggal);
            } else if (tanggal.isAfter(LocalDate.now())) {
                galat.add("- Tanggal tidak boleh di masa depan.");
                tandaiError(dpTanggal);
            }

            int tahun = 0;
            try {
                tahun = Integer.parseInt(tfTahun.getText().trim());
                int tahunSekarang = LocalDate.now().getYear();
                if (tahun < 1901 || tahun > tahunSekarang) {
                    galat.add("- Tahun rilis harus antara 1901 dan " + tahunSekarang + ".");
                    tandaiError(tfTahun);
                }
            } catch (NumberFormatException e) {
                galat.add("- Tahun rilis harus berupa angka bulat.");
                tandaiError(tfTahun);
            }

            int angka = 0;
            String namaAngka = anime ? "Jumlah episode" : "Jumlah volume";
            try {
                angka = Integer.parseInt(tfAngka.getText().trim());
                if (angka <= 0) {
                    galat.add("- " + namaAngka + " harus lebih dari 0.");
                    tandaiError(tfAngka);
                }
            } catch (NumberFormatException e) {
                galat.add("- " + namaAngka + " harus berupa angka bulat.");
                tandaiError(tfAngka);
            }

            if (!galat.isEmpty()) {
                lblErrorForm.setText(String.join("\n", galat));
                lblStatus.setText("Validasi gagal: " + galat.size() + " kesalahan pada form.");
                DialogHelper.warning("Validasi Gagal",
                        "Terdapat " + galat.size() + " kesalahan input:\n" + String.join("\n", galat));
                return;
            }

            itemKoleksi baru;
            if (anime) {
                baru = new Anime(judul, genre, tahun, angka, teks);
            } else {
                baru = new LightNovel(judul, genre, tahun, angka, teks);
            }
            baru.setSinopsis(taSinopsis.getText().trim());
            baru.setTanggalDitambahkan(tanggal);
            baru.setFavorit(chkFavorit.isSelected());
            arsipManager.tambahKoleksi(baru);
            TransaksiPeminjaman.catatLog("Koleksi ditambahkan: " + judul);

            handleBersih();
            refreshSemua();
            lblStatus.setText("Sukses: Koleksi \"" + judul + "\" berhasil ditambahkan.");
            DialogHelper.info("Berhasil", "Koleksi \"" + judul + "\" berhasil ditambahkan.");

        } catch (NullPointerException e) {
            DialogHelper.error("Kesalahan Sistem",
                    "Ada komponen/pilihan yang bernilai kosong (null). Periksa kembali form.");
            e.printStackTrace();
        } catch (Exception e) {
            DialogHelper.error("Gagal Menyimpan", "Koleksi gagal dibuat: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBersih() {
        tfJudul.clear();
        cbGenre.setValue(null);
        tfTahun.clear();
        tfAngka.clear();
        tfTeks.clear();
        dpTanggal.setValue(LocalDate.now());
        taSinopsis.clear();
        chkFavorit.setSelected(false);
        resetIndikatorForm();
    }

    @FXML
    private void handleFilterGenre() {
        DialogHelper.inputTeks("Filter Genre", "Cari koleksi berdasarkan genre",
                "Masukkan genre:", "Fantasy").ifPresent(genre -> {
            try {
                if (genre.trim().isEmpty()) {
                    DialogHelper.warning("Input Kosong", "Genre tidak boleh kosong.");
                    return;
                }
                List<itemKoleksi> hasil = arsipManager.cariGenreList(genre);
                tampilkanKoleksi(hasil);
                lblStatus.setText("Filter genre '" + genre + "': " + hasil.size() + " koleksi ditemukan.");
            } catch (KoleksiTidakDitemukanException e) {
                DialogHelper.warning("Koleksi Tidak Ditemukan", e.getMessage());
                lblStatus.setText("[PERINGATAN] " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleFilterJenis() {
        DialogHelper.pilih("Filter Jenis", "Tampilkan jenis koleksi tertentu", "Jenis:",
                List.of("Semua", "Anime", "Light Novel"), "Semua").ifPresent(jenis -> {
            List<itemKoleksi> hasil = new ArrayList<>();
            for (itemKoleksi k : arsipManager.getDaftarKoleksi()) {
                boolean cocok = jenis.equals("Semua")
                        || (jenis.equals("Anime") && k instanceof Anime)
                        || (jenis.equals("Light Novel") && k instanceof LightNovel);
                if (cocok) {
                    hasil.add(k);
                }
            }
            tampilkanKoleksi(hasil);
            lblStatus.setText("Filter jenis '" + jenis + "': " + hasil.size() + " koleksi.");
        });
    }

    @FXML
    private void handleResetFilter() {
        tfCari.clear();
        refreshSemua();
        lblStatus.setText("Filter direset. Menampilkan seluruh koleksi.");
    }

    @FXML
    private void handleUbahJudul() {
        itemKoleksi dipilih = lvKoleksi.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Memilih", "Pilih satu koleksi pada daftar terlebih dahulu.");
            return;
        }
        DialogHelper.inputTeks("Ubah Judul", "Perbarui judul koleksi", "Judul baru:",
                dipilih.getJudul()).ifPresent(judulBaru -> {
            String baru = judulBaru.trim();
            if (baru.isEmpty()) {
                DialogHelper.warning("Validasi Gagal", "Judul baru tidak boleh kosong.");
            } else if (arsipManager.judulSudahAda(baru, dipilih)) {
                DialogHelper.warning("Validasi Gagal", "Judul '" + baru + "' sudah dipakai koleksi lain.");
            } else {
                String lama = dipilih.getJudul();
                dipilih.setJudul(baru);
                TransaksiPeminjaman.catatLog("Judul diubah: " + lama + " -> " + baru);
                refreshSemua();
                lblStatus.setText("Judul diubah dari '" + lama + "' menjadi '" + baru + "'.");
                DialogHelper.info("Berhasil", "Judul koleksi berhasil diperbarui.");
            }
        });
    }

    @FXML
    private void handleHapus() {
        itemKoleksi dipilih = lvKoleksi.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            DialogHelper.warning("Belum Memilih", "Pilih satu koleksi pada daftar terlebih dahulu.");
            return;
        }
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus Data Koleksi",
                "Apakah Anda yakin ingin menghapus \"" + dipilih.getJudul() + "\"?");
        if (setuju) {
            arsipManager.hapusKoleksi(dipilih);
            TransaksiPeminjaman.catatLog("Koleksi dihapus: " + dipilih.getJudul());
            refreshSemua();
            lblStatus.setText("Koleksi \"" + dipilih.getJudul() + "\" telah dihapus.");
            DialogHelper.info("Terhapus", "Data koleksi telah dihapus.");
        } else {
            lblStatus.setText("Penghapusan dibatalkan oleh pengguna.");
        }
    }

    @FXML
    private void handleSimpan() {
        try {
            arsipManager.simpanDataKeFile();
            TransaksiPeminjaman.catatLog("Data disimpan ke file (Serialization)");
            lblStatus.setText("Data berhasil disimpan ke data_arsip.dat.");
            DialogHelper.info("Tersimpan", "Seluruh data koleksi & anggota berhasil disimpan.");
        } catch (Exception e) {
            DialogHelper.error("Gagal Menyimpan", e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        if (DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari dashboard?",
                "Data akan disimpan otomatis sebelum kembali ke halaman login.")) {
            arsipManager.simpanDataKeFile();
            if (onLogout != null) {
                onLogout.run();
            }
        }
    }

    @FXML
    private void handleTambahAnggota() {
        lblErrorNpm.setText("");
        lblErrorNama.setText("");
        lblErrorEmail.setText("");
        tfNpm.setStyle("");
        tfNama.setStyle("");
        tfEmail.setStyle("");

        boolean valid = true;
        String npm = tfNpm.getText().trim();
        String nama = tfNama.getText().trim();
        String email = tfEmail.getText().trim();

        try {
            if (npm.isEmpty()) {
                lblErrorNpm.setText("NPM wajib diisi.");
                tandaiError(tfNpm);
                valid = false;
            } else if (!npm.matches("\\d{10}")) {
                lblErrorNpm.setText("NPM harus terdiri dari tepat 10 digit angka.");
                tandaiError(tfNpm);
                valid = false;
            } else if (arsipManager.npmSudahAda(npm)) {
                lblErrorNpm.setText("NPM sudah terdaftar atas nama anggota lain.");
                tandaiError(tfNpm);
                valid = false;
            }

            if (nama.isEmpty()) {
                lblErrorNama.setText("Nama wajib diisi.");
                tandaiError(tfNama);
                valid = false;
            } else if (!nama.matches("^[\\p{L} .'-]{3,}$")) {
                lblErrorNama.setText("Nama minimal 3 karakter dan hanya berisi huruf.");
                tandaiError(tfNama);
                valid = false;
            }

            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                lblErrorEmail.setText("Format email tidak valid (contoh: nama@domain.com).");
                tandaiError(tfEmail);
                valid = false;
            }

            if (!valid) {
                lblStatus.setText("Validasi anggota gagal. Periksa pesan error di bawah kolom.");
                DialogHelper.warning("Validasi Gagal", "Data anggota belum valid. Periksa kolom bertanda merah.");
                return;
            }

            arsipManager.tambahAnggota(new Anggota(npm, nama, email));
            TransaksiPeminjaman.catatLog("Anggota ditambahkan: " + nama + " (" + npm + ")");
            tfNpm.clear();
            tfNama.clear();
            tfEmail.clear();
            refreshSemua();
            lblStatus.setText("Anggota " + nama + " berhasil didaftarkan.");
            DialogHelper.info("Berhasil", "Anggota " + nama + " berhasil didaftarkan.");
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Gagal menambah anggota: " + e.getMessage());
        }
    }

    @FXML
    private void handlePinjam() {
        lblErrorPinjam.setText("");
        try {
            Anggota peminjam = cbAnggota.getValue();
            itemKoleksi item = cbItemPinjam.getValue();

            if (peminjam == null || item == null) {
                lblErrorPinjam.setText("Pilih anggota dan light novel terlebih dahulu.");
                DialogHelper.warning("Data Belum Lengkap", "Pilih anggota dan light novel yang akan dipinjam.");
                return;
            }
            if (item instanceof LightNovel ln && ln.getPeminjam() != null) {
                lblErrorPinjam.setText("'" + item.getJudul() + "' sedang dipinjam oleh " + ln.getPeminjam() + ".");
                DialogHelper.warning("Tidak Tersedia",
                        "'" + item.getJudul() + "' sedang dipinjam oleh " + ln.getPeminjam() + ".");
                return;
            }

            TransaksiPeminjaman.prosesPinjam(peminjam, item);
            refreshSemua();
            handleMuatLog();
            lblStatus.setText("'" + item.getJudul() + "' berhasil dipinjam oleh " + peminjam.getNama() + ".");
            DialogHelper.info("Peminjaman Berhasil",
                    "'" + item.getJudul() + "' dipinjam oleh " + peminjam.getNama() + ".");
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Peminjaman gagal: " + e.getMessage());
        }
    }

    @FXML
    private void handleRating() {
        lblErrorRating.setText("");
        tfRating.setStyle("");
        try {
            itemKoleksi item = cbItemRating.getValue();
            if (item == null) {
                lblErrorRating.setText("Pilih koleksi yang akan dinilai.");
                DialogHelper.warning("Data Belum Lengkap", "Pilih koleksi yang akan diberi rating.");
                return;
            }
            double nilai = Double.parseDouble(tfRating.getText().trim().replace(',', '.'));
            Aninovelarchive2.validasiRating(nilai);

            if (item instanceof DapatDinilai) {
                ((DapatDinilai) item).beriRating(nilai);
                TransaksiPeminjaman.catatLog("Rating: " + item.getJudul() + " diberi nilai " + nilai + "/10");
                tfRating.clear();
                refreshSemua();
                handleMuatLog();
                lblStatus.setText("Rating '" + item.getJudul() + "' diset menjadi " + nilai + "/10.");
                DialogHelper.info("Rating Tersimpan", "Rating '" + item.getJudul() + "' = " + nilai + "/10.");
            } else {
                DialogHelper.warning("Tidak Dapat Dinilai", "Item ini tidak dapat dinilai.");
            }
        } catch (NumberFormatException e) {
            lblErrorRating.setText("Rating harus berupa angka (contoh: 8.5).");
            tfRating.setStyle(STYLE_ERROR);
            DialogHelper.error("Input Tidak Valid", "Kolom rating hanya boleh diisi angka.");
        } catch (Exception e) {
            lblErrorRating.setText(e.getMessage());
            DialogHelper.warning("Validasi Gagal", e.getMessage());
        }
    }

    @FXML
    private void handleMuatLog() {
        taLog.setText(TransaksiPeminjaman.getLogTeks());
    }
}
