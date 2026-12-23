package com.norteads.NorteAds.Management.requests;

import com.norteads.NorteAds.Campaign.Enums.CampType;

import java.math.BigDecimal;

public record CampaignCreateRequest(
    String campName,
    BigDecimal budget,
    CampType campType
) {
}
