package com.norteads.NorteAds.Client;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    @Override
    boolean existsById(Long aLong);

    Optional<Client> findById(Long id);

}
