package com.norteads.NorteAds.Campaign.Response;

import com.norteads.NorteAds.Campaign.Campaign;
import com.norteads.NorteAds.Campaign.Results.Response.ResultsResponse;
import com.norteads.NorteAds.Campaign.Results.Results;

import java.util.List;

public record CampaignResponse(
        String campName,
        List<ResultsResponse> results
) {
    public static CampaignResponse fromEntity(Campaign campaign, List<Results> results){
        List<ResultsResponse> resultsResponses = results.stream()
                .map(result -> new ResultsResponse(
                        result.getLeads(),
                        result.getReach(),
                        result.getSpend(),
                        result.getViews(),
                        result.getClicks()
                ))
                .toList();

        return new CampaignResponse(campaign.getCampName(), resultsResponses);
    }
}
