package com.mycompany.aninovelarchive2;

import java.io.Serializable;

public class Anggota implements Serializable {
    private static final long serialVersionUID = 1L;

    private String npm;
    private String nama;

    public Anggota(String npm, String nama) {
        this.npm = npm;
        this.nama = nama;
    }

    public String getNpm() {
        return npm;
    }

    public String getNama() {
        return nama;
    }
}