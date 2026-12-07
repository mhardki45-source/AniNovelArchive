package com.mycompany.aninovelarchive2;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class TransaksiPeminjaman {
    private static final String FILE_LOG = "log_transaksi.txt";

    public static void prosesPinjam(Anggota anggota, itemKoleksi koleksi) {
        System.out.println("\n--------------------------------------------------");
        System.out.println("            STRUK TRANSAKSI PEMINJAMAN            ");
        System.out.println("--------------------------------------------------");
        System.out.println("Peminjam : " + anggota.getNama() + " (NPM: " + anggota.getNpm() + ")");
        System.out.println("Item     : " + koleksi.getJudul() + " (" + koleksi.getGenre() + ")");
        System.out.println("Status   : Berhasil dicatat di sistem arsip.");

        if (koleksi instanceof DapatDipinjam) {
            ((DapatDipinjam) koleksi).prosesPinjam(anggota.getNama());
        } else {
            System.out.println("   -> Item ini tidak mendukung peminjaman fisik/digital.");
        }
        System.out.println("--------------------------------------------------");

        catatLog("Peminjam: " + anggota.getNama() + " (NPM: " + anggota.getNpm()
                + ") | Item: " + koleksi.getJudul());
    }

    public static void catatLog(String aktivitas) {
        FileWriter pipaTulis = null;
        try {
            pipaTulis = new FileWriter(FILE_LOG, true);
            String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            pipaTulis.write("[" + waktu + "] " + aktivitas + "\n");
            pipaTulis.close();
            System.out.println("   -> [LOG] Aktivitas dicatat ke " + FILE_LOG);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log ke file. " + e.getMessage());
        } finally {
            try {
                if (pipaTulis != null) {
                    pipaTulis.close();
                }
            } catch (IOException ignored) {
            }
        }
    }

    public static String getLogTeks() {
        File fileLog = new File(FILE_LOG);
        if (!fileLog.exists()) {
            return "Belum ada log transaksi.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membuka file log.";
        }
        return sb.length() == 0 ? "Log masih kosong." : sb.toString();
    }

    public static void bacaLog() {
        System.out.println("\n--- Riwayat Log Transaksi ---");
        File fileLog = new File(FILE_LOG);
        if (!fileLog.exists()) {
            System.out.println("Belum ada log transaksi.");
            return;
        }
        try {
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
        System.out.println("--- Akhir Log ---");
    }
}
