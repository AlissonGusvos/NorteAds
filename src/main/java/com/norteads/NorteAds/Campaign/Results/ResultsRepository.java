package com.norteads.NorteAds.Campaign.Results;

import com.norteads.NorteAds.Campaign.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResultsRepository extends JpaRepository<Results, Long> {

    @Override
    boolean existsById(Long aLong);

    List<Results> findByCampaignId(Campaign campaign);
}
