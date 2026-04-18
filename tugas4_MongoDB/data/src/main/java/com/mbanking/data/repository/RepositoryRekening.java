package com.mbanking.data.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mbanking.data.model.ModelRekening;
import com.mbanking.data.model.ModelUser;

public interface RepositoryRekening extends MongoRepository<ModelRekening, String> {
    Optional<ModelRekening> findByNomorRekening(String nomorRekening);
    boolean existsByNomorRekening(String nomorRekening);
    List<ModelRekening> findByNomorRekeningAndNama(String nomorRekening, String nama);
    List<ModelRekening> findByUser(ModelUser user);
    Optional<ModelRekening> findFirstByUser(ModelUser user);
}

