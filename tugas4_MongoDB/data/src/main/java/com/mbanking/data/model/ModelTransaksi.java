package com.mbanking.data.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "transaksi") // nama koleksi MongoDB
public class ModelTransaksi {

    @Id
    private String id; // MongoDB biasanya pakai ObjectId sebagai String
    @Indexed(unique = true)
    private String nomorRekening;
    private TipeTransaksi tipe;
    private BigDecimal jumlah;
    private LocalDateTime waktu;
    private String keterangan;

    public ModelTransaksi() {}

    public ModelTransaksi(String nomorRekening, TipeTransaksi tipe, BigDecimal jumlah, LocalDateTime waktu, String keterangan) {
        this.nomorRekening = nomorRekening;
        this.tipe = tipe;
        this.jumlah = jumlah;
        this.waktu = waktu;
        this.keterangan = keterangan;
    }

    public enum TipeTransaksi {
        MASUK, KELUAR
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNomorRekening() {
        return nomorRekening;
    }

    public void setNomorRekening(String nomorRekening) {
        this.nomorRekening = nomorRekening;
    }

    public TipeTransaksi getTipe() {
        return tipe;
    }

    public void setTipe(TipeTransaksi tipe) {
        this.tipe = tipe;
    }

    public BigDecimal getJumlah() {
        return jumlah;
    }

    public void setJumlah(BigDecimal jumlah) {
        this.jumlah = jumlah;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public void setWaktu(LocalDateTime waktu) {
        this.waktu = waktu;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
