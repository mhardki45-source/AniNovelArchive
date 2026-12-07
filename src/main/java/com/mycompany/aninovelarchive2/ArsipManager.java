package com.mycompany.aninovelarchive2;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class ArsipManager {
    private String namaSistem;
    private RuangArsip ruangArsipUtama;
    private ArrayList<itemKoleksi> daftarKoleksi;
    private HashMap<String, Anggota> dataAnggota;

    public ArsipManager(String namaSistem) {
        this.namaSistem = namaSistem;
        this.ruangArsipUtama = new RuangArsip("Ruang Server & Arsip Utama", 100);
        this.daftarKoleksi = new ArrayList<>();
        this.dataAnggota = new HashMap<>();
    }

    public void bukaSistem() {
        System.out.println("\n*** Menginisialisasi Sistem: " + namaSistem + " ***");
        ruangArsipUtama.bukaRuangArsip();
    }

    public void tambahKoleksi(itemKoleksi k) {
        daftarKoleksi.add(k);
        System.out.println("Sukses! Koleksi baru ditambahkan. (Total Koleksi: " + daftarKoleksi.size() + ")");
    }

    public void tambahAnggota(Anggota a) {
        dataAnggota.put(a.getNpm(), a);
        System.out.println("Berhasil menambahkan anggota: " + a.getNama() + " (" + a.getNpm() + ")");
    }

    public void lihatSemuaKoleksi() {
        if (daftarKoleksi.isEmpty()) {
            System.out.println("Belum ada koleksi yang tersimpan.");
        } else {
            for (int i = 0; i < daftarKoleksi.size(); i++) {
                System.out.print((i + 1) + ". ");
                daftarKoleksi.get(i).tampilkanInfo();
            }
        }
    }

    public void cariKoleksi(String genre) throws KoleksiTidakDitemukanException {
        System.out.println("\n--- Hasil Pencarian Genre: " + genre + " ---");
        boolean ditemukan = false;
        for (int i = 0; i < daftarKoleksi.size(); i++) {
            if (daftarKoleksi.get(i).getGenre().equalsIgnoreCase(genre)) {
                daftarKoleksi.get(i).tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new KoleksiTidakDitemukanException("Gagal: Koleksi dengan genre '" + genre + "' tidak terdaftar.");
        }
    }

    public void cariAnggota(String npm) {
        if (dataAnggota.containsKey(npm)) {
            Anggota a = dataAnggota.get(npm);
            System.out.println("Ditemukan! NPM: " + a.getNpm() + " | Nama: " + a.getNama());
        } else {
            System.out.println("Anggota dengan NPM tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaAnggota() {
        System.out.println("Total Anggota Terdaftar: " + dataAnggota.size());
        for (Anggota a : dataAnggota.values()) {
            System.out.println("- NPM: " + a.getNpm() + " | Nama: " + a.getNama());
        }
    }

    public Anggota getAnggota(String npm) {
        return dataAnggota.get(npm);
    }

    public itemKoleksi getKoleksiInt(int index) {
        return daftarKoleksi.get(index);
    }

    public int getJumlahKoleksi() {
        return daftarKoleksi.size();
    }

    public List<itemKoleksi> getDaftarKoleksi() {
        return new ArrayList<>(daftarKoleksi);
    }

    public List<Anggota> getDaftarAnggota() {
        List<Anggota> hasil = new ArrayList<>(dataAnggota.values());
        hasil.sort(Comparator.comparing(Anggota::getNpm));
        return hasil;
    }

    public boolean judulSudahAda(String judul, itemKoleksi kecuali) {
        for (itemKoleksi k : daftarKoleksi) {
            if (k != kecuali && k.getJudul().equalsIgnoreCase(judul.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean npmSudahAda(String npm) {
        return dataAnggota.containsKey(npm);
    }

    public void hapusKoleksi(itemKoleksi k) {
        if (daftarKoleksi.remove(k)) {
            itemKoleksi.totalKoleksi--;
        }
    }

    public List<itemKoleksi> cariLive(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getDaftarKoleksi();
        }
        String kunci = kataKunci.trim().toLowerCase();
        List<itemKoleksi> hasil = new ArrayList<>();
        for (itemKoleksi k : daftarKoleksi) {
            if (k.getJudul().toLowerCase().contains(kunci) || k.getGenre().toLowerCase().contains(kunci)) {
                hasil.add(k);
            }
        }
        return hasil;
    }

    public List<itemKoleksi> cariGenreList(String genre) throws KoleksiTidakDitemukanException {
        List<itemKoleksi> hasil = new ArrayList<>();
        for (itemKoleksi k : daftarKoleksi) {
            if (k.getGenre().equalsIgnoreCase(genre.trim())) {
                hasil.add(k);
            }
        }
        if (hasil.isEmpty()) {
            throw new KoleksiTidakDitemukanException("Koleksi dengan genre '" + genre + "' tidak terdaftar.");
        }
        return hasil;
    }

    public String getNamaSistem() {
        return namaSistem;
    }

    public int getJumlahAnggota() {
        return dataAnggota.size();
    }

    public String getSemuaKoleksiTeks() {
        if (daftarKoleksi.isEmpty()) {
            return "Belum ada koleksi yang tersimpan.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarKoleksi.size(); i++) {
            sb.append(i + 1).append(". ").append(daftarKoleksi.get(i).getInfoTeks()).append("\n");
        }
        return sb.toString();
    }

    public String cariKoleksiLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaKoleksiTeks();
        }
        String kunci = kataKunci.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarKoleksi.size(); i++) {
            itemKoleksi k = daftarKoleksi.get(i);
            if (k.getJudul().toLowerCase().contains(kunci) || k.getGenre().toLowerCase().contains(kunci)) {
                sb.append(i + 1).append(". ").append(k.getInfoTeks()).append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada koleksi yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public String getSemuaAnggotaTeks() {
        StringBuilder sb = new StringBuilder("Total Anggota Terdaftar: " + dataAnggota.size() + "\n");
        for (Anggota a : dataAnggota.values()) {
            sb.append("- NPM: ").append(a.getNpm()).append(" | Nama: ").append(a.getNama()).append("\n");
        }
        return sb.toString();
    }

    private static final String FILE_DATA = "data_arsip.dat";

    public void simpanDataKeFile() {
        ObjectOutputStream mesinPembeku = null;
        try {
            FileOutputStream fileKeluar = new FileOutputStream(FILE_DATA);
            mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarKoleksi);
            mesinPembeku.writeObject(this.dataAnggota);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke " + FILE_DATA
                    + " (" + daftarKoleksi.size() + " koleksi, " + dataAnggota.size() + " anggota).");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        } finally {
            try {
                if (mesinPembeku != null) {
                    mesinPembeku.close();
                }
            } catch (Exception ignored) {
            }
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File cekFile = new File(FILE_DATA);
        if (!cekFile.exists()) {
            System.out.println("-> [SYSTEM LOG] File " + FILE_DATA + " belum ada (kemungkinan pertama kali dijalankan).");
            return false;
        }
        ObjectInputStream mesinPembangkit = null;
        try {
            FileInputStream fileMasuk = new FileInputStream(cekFile);
            mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarKoleksi = (ArrayList<itemKoleksi>) mesinPembangkit.readObject();
            this.dataAnggota = (HashMap<String, Anggota>) mesinPembangkit.readObject();

            itemKoleksi.totalKoleksi = this.daftarKoleksi.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data berhasil dimuat ulang (Deserialization) dari " + FILE_DATA
                    + " (" + daftarKoleksi.size() + " koleksi, " + dataAnggota.size() + " anggota).");
            return true;
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        } finally {
            try {
                if (mesinPembangkit != null) {
                    mesinPembangkit.close();
                }
            } catch (Exception ignored) {
            }
        }
    }
}
