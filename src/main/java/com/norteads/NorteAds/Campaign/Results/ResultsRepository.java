package com.norteads.NorteAds.Campaign.Results;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultsRepository extends JpaRepository<Results, Long> {

    @Override
    boolean existsById(Long aLong);
}
