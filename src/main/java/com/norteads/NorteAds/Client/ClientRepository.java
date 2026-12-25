package com.norteads.NorteAds.Client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Override
    boolean existsById(Long aLong);

    boolean existsByClientUserEmail(String email);

    Optional<Client> findById(Long id);
    Optional<Client> findByClientUserEmail(String email);

    List<Client> findAllByManagerId_Id(Long managerId);

}
