package com.mbanking.data.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "users") // Menyatakan koleksi MongoDB
public class ModelUser {
    @Id
    private String idUser;
    @Indexed(unique = true)
    private String username;
    @Indexed(unique = true)
    private String email;
    private String kataSandi;
    private String konfirmasiKataSandi;
    private String notelp;

    @DBRef // Referensi ke dokumen lain (optional)
    @JsonIgnore
    private ModelRekening nomorRekening;

    // Getter dan Setter
    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getKataSandi() {
        return kataSandi;
    }

    public void setKataSandi(String kataSandi) {
        this.kataSandi = kataSandi;
    }

    public String getKonfirmasiKataSandi() {
        return konfirmasiKataSandi;
    }

    public void setKonfirmasiKataSandi(String konfirmasiKataSandi) {
        this.konfirmasiKataSandi = konfirmasiKataSandi;
    }

    public String getNotelp() {
        return notelp;
    }

    public void setNotelp(String notelp) {
        this.notelp = notelp;
    }

    public ModelRekening getNomorRekening() {
        return nomorRekening;
    }

    public void setNomorRekening(ModelRekening nomorRekening) {
        this.nomorRekening = nomorRekening;
    }
}
