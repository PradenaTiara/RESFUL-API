package com.mbanking.data.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mbanking.data.model.ModelBankTujuan;

public interface RepositoryBankTujuan extends MongoRepository<ModelBankTujuan, String> {
    Optional<ModelBankTujuan> findByNomorRekeningAndNamaBank(String nomorRekening, String namaBank);
    Optional<ModelBankTujuan> findByNomorRekening(String nomorRekening);
}

