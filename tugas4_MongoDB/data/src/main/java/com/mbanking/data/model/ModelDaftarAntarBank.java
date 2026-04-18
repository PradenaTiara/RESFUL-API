package com.mbanking.data.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "daftar_antar_bank")
public class ModelDaftarAntarBank {

    @Id
    private String id;
    private String namaBank;
    private String nomorRekening;
    private String namaPemilik;

    @DBRef
    @JsonIgnore
    private ModelUser user;

    // Constructors
    public ModelDaftarAntarBank() {
    }

    public ModelDaftarAntarBank(String id, String namaBank, String nomorRekening, String namaPemilik, ModelUser user) {
        this.id = id;
        this.namaBank = namaBank;
        this.nomorRekening = nomorRekening;
        this.namaPemilik = namaPemilik;
        this.user = user;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNamaBank() {
        return namaBank;
    }

    public void setNamaBank(String namaBank) {
        this.namaBank = namaBank;
    }

    public String getNomorRekening() {
        return nomorRekening;
    }

    public void setNomorRekening(String nomorRekening) {
        this.nomorRekening = nomorRekening;
    }

    public String getNamaPemilik() {
        return namaPemilik;
    }

    public void setNamaPemilik(String namaPemilik) {
        this.namaPemilik = namaPemilik;
    }

    public ModelUser getUser() {
        return user;
    }

    public void setUser(ModelUser user) {
        this.user = user;
    }
}
