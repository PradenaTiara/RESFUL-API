package com.mbanking.data.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.mbanking.data.model.ModelDaftarAntarBank;
import com.mbanking.data.model.ModelUser;

public interface RepositoryDaftarAntarBank extends MongoRepository<ModelDaftarAntarBank, String> {

    List<ModelDaftarAntarBank> findByUser(ModelUser user);
    boolean existsByUserAndNomorRekening(ModelUser user, String nomorRekening);

    @Query(value = "{ 'user.username' : ?0 }", fields = "{ 'id' : 1, 'namaBank' : 1, 'nomorRekening' : 1, 'namaPemilik' : 1 }")
    List<ModelDaftarAntarBank> findListByUsername(String username);

    Optional<ModelDaftarAntarBank> findByUserAndNomorRekening(ModelUser user, String nomorRekening);

}

