package com.example.kti_pms.model;

import java.io.Serializable;

public class MarketData implements Serializable {

    private String id;              // ID unik (wajib kalau mau ke detail)
    private String nama;
    private String alamat;
    private String tanggalLahir;
    private String jenisTanaman;
    private String kodeTanaman;
    private String usia;
    private String diameter;
    private String luasLahan;
    private String catatan;
    private String fotoUrl;         // disimpan sebagai String URL / path
    private boolean approved;       // indikator disetujui

    // 🔥 Constructor kosong (WAJIB untuk Firebase)
    public MarketData() {
    }

    // 🔥 Constructor lengkap
    public MarketData(String id, String nama, String alamat, String tanggalLahir,
                      String jenisTanaman, String kodeTanaman, String usia,
                      String diameter, String luasLahan, String catatan,
                      String fotoUrl, boolean approved) {

        this.id = id;
        this.nama = nama;
        this.alamat = alamat;
        this.tanggalLahir = tanggalLahir;
        this.jenisTanaman = jenisTanaman;
        this.kodeTanaman = kodeTanaman;
        this.usia = usia;
        this.diameter = diameter;
        this.luasLahan = luasLahan;
        this.catatan = catatan;
        this.fotoUrl = fotoUrl;
        this.approved = approved;
    }

    // ==========================
    //       GETTER SETTER
    // ==========================

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    public String getTanggalLahir() { return tanggalLahir; }
    public void setTanggalLahir(String tanggalLahir) { this.tanggalLahir = tanggalLahir; }

    public String getJenisTanaman() { return jenisTanaman; }
    public void setJenisTanaman(String jenisTanaman) { this.jenisTanaman = jenisTanaman; }

    public String getKodeTanaman() { return kodeTanaman; }
    public void setKodeTanaman(String kodeTanaman) { this.kodeTanaman = kodeTanaman; }

    public String getUsia() { return usia; }
    public void setUsia(String usia) { this.usia = usia; }

    public String getDiameter() { return diameter; }
    public void setDiameter(String diameter) { this.diameter = diameter; }

    public String getLuasLahan() { return luasLahan; }
    public void setLuasLahan(String luasLahan) { this.luasLahan = luasLahan; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public String getFotoUrl() { return fotoUrl; }
    public void setFotoUrl(String fotoUrl) { this.fotoUrl = fotoUrl; }

    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
}
