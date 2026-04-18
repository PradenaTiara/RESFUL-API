package com.mbanking.data.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "daftar_antar_rekening")
public class ModelDaftarAntarRekening {

    @Id
    private String id;
    private String nomorRekeningTujuan;
    private String namaPemilikRekening;

    @DBRef
    private ModelUser user;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public ModelUser getUser() {
        return user;
    }

    public void setUser(ModelUser user) {
        this.user = user;
    }

    public String getNomorRekeningTujuan() {
        return nomorRekeningTujuan;
    }

    public void setNomorRekeningTujuan(String nomorRekeningTujuan) {
        this.nomorRekeningTujuan = nomorRekeningTujuan;
    }

    public String getNamaPemilikRekening() {
        return namaPemilikRekening;
    }

    public void setNamaPemilikRekening(String namaPemilikRekening) {
        this.namaPemilikRekening = namaPemilikRekening;
    }
}
