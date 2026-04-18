package com.mbanking.data.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.mbanking.data.model.ModelTransaksi;

public interface RepositoryTransaksi extends MongoRepository<ModelTransaksi, String> {
    List<ModelTransaksi> findByNomorRekeningInOrderByWaktuDesc(List<String> nomorRekening);
}

