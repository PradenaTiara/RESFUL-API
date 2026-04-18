package com.mbanking.data.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mbanking.data.model.ModelDaftarAntarRekening;
import com.mbanking.data.model.ModelUser;

public interface RepositoryDaftarAntarRekening extends MongoRepository<ModelDaftarAntarRekening, String> {
    List<ModelDaftarAntarRekening> findByUser(ModelUser user);
    
    boolean existsByUserAndNomorRekeningTujuan(ModelUser user, String nomorRekeningTujuan);

    Optional<ModelDaftarAntarRekening> findByUserAndNomorRekeningTujuan(ModelUser user, String nomorRekeningTujuan);


}
