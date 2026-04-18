package com.mbanking.data.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "rekening")
public class ModelRekening {
    @Id
    private String id;
    private String nomorRekening;
    private String nama;
    private int pin;
    private BigDecimal saldo;

    @DBRef // referensi ke dokumen user (bukan embed)
    @JsonIgnore
    private ModelUser user;

    // Constructors
    public ModelRekening() {}

    public ModelRekening(String id, String nama, String nomorRekening) {
        this.id = id;
        this.nama = nama;
        this.nomorRekening = nomorRekening;
    }

    // Getters and Setters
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

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getPin() {
        return pin;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }

    public ModelUser getUser() {
        return user;
    }

    public void setUser(ModelUser user) {
        this.user = user;
    }
}
