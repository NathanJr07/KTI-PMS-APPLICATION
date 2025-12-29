package com.example.kti_pms.room;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "market")
public class MarketEntity {

    @PrimaryKey
    @NonNull
    private String id;

    @ColumnInfo(name = "nama")
    private String nama;

    @ColumnInfo(name = "jenis")
    private String jenis;

    @ColumnInfo(name = "volume")
    private String volume;

    @ColumnInfo(name = "harga")
    private String harga;

    @ColumnInfo(name = "tanggal")
    private String tanggal;

    @ColumnInfo(name = "imagePath")
    private String imagePath;

    // 🔥 WAJIB DITAMBAHKAN
    @ColumnInfo(name = "status")
    private String status;  // "Pending" / "Disetujui"

    // Constructor
    public MarketEntity(@NonNull String id, String nama, String jenis, String volume,
                        String harga, String tanggal, String imagePath, String status) {
        this.id = id;
        this.nama = nama;
        this.jenis = jenis;
        this.volume = volume;
        this.harga = harga;
        this.tanggal = tanggal;
        this.imagePath = imagePath;
        this.status = status;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getJenis() { return jenis; }
    public void setJenis(String jenis) { this.jenis = jenis; }

    public String getVolume() { return volume; }
    public void setVolume(String volume) { this.volume = volume; }

    public String getHarga() { return harga; }
    public void setHarga(String harga) { this.harga = harga; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    // 🔥 getter & setter STATUS
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
