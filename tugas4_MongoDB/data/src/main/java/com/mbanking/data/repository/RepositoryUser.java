package com.mbanking.data.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import com.mbanking.data.model.ModelUser;

public interface RepositoryUser extends MongoRepository<ModelUser, String> {
    Optional<ModelUser> findByUsername(String username);
    List<ModelUser> findByEmail(String email);
    boolean existsByUsername(String username);

    @Query("{ 'idUser': ?0, 'username': ?1 }")
    List<ModelUser> findByIdUserAndUsernameCustom(int idUser, String username);

    @Query("{ 'username': { $regex: ?0, $options: 'i' } }")
    List<ModelUser> findByUsernameLikeRegex(String username);
}
