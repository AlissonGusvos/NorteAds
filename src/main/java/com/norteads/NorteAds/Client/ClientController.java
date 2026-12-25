package com.norteads.NorteAds.Client;

import com.norteads.NorteAds.Campaign.CampaignService;
import com.norteads.NorteAds.Campaign.Response.CampaignResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final CampaignService campaignService;

    public ClientController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping("/{campId}")
    public ResponseEntity<CampaignResponse> getCampaign(@PathVariable Long campId, Authentication authentication){
        return campaignService.getCampaign(campId, authentication);
    }

}
