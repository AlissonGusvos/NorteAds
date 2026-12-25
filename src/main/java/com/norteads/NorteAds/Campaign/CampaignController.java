package com.norteads.NorteAds.Campaign;

import com.norteads.NorteAds.Campaign.Results.Request.ResultsRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/{clientId}/campaign/{campId}")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping("/create-results")
    public ResponseEntity<?> createResults(@PathVariable Long clientId, @PathVariable Long campId, @RequestBody ResultsRequest resultsRequest, Authentication authentication){
        return campaignService.createResults(clientId, campId, resultsRequest, authentication);
    }

}
