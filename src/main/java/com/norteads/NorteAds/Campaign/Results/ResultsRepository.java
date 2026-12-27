package com.norteads.NorteAds.Campaign.Results;

import com.norteads.NorteAds.Campaign.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResultsRepository extends JpaRepository<Results, Long> {

    @Override
    boolean existsById(Long aLong);

    List<Results> findByCampaignId(Campaign campaign);

    Optional<Results> findByCampaignId_CampaignId(Long campaignId);
}
