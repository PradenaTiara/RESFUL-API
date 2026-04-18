package com.mbanking.data.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "bank_tujuan")
public class ModelBankTujuan {

    @Id
    private String id;
    private String namaBank;
    private String nomorRekening;
    private String namaPemilik;

    public ModelBankTujuan() {
    }

    public ModelBankTujuan(String namaBank, String nomorRekening, String namaPemilik) {
        this.namaBank = namaBank;
        this.nomorRekening = nomorRekening;
        this.namaPemilik = namaPemilik;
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
}
