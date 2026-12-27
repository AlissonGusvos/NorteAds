package com.norteads.NorteAds.Management;

import com.norteads.NorteAds.Campaign.Results.Request.ResultsRequest;
import com.norteads.NorteAds.Management.requests.CampaignCreateRequest;
import com.norteads.NorteAds.Management.requests.ClientCreateRequest;
import com.norteads.NorteAds.Management.responses.ClientListResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/manager")
public class ManagerController {

    private final ManagerService managerService;

    public ManagerController(ManagerService managerService) {
        this.managerService = managerService;
    }

    @PostMapping("/create-client")
    public ResponseEntity<?> createClientProfile(@RequestBody ClientCreateRequest request, Authentication authentication){
        return managerService.createClientProfile(request, authentication);
    }

    @PostMapping("/{id}/create-camp")
    public ResponseEntity<?> createCampaign(@PathVariable Long id, @RequestBody CampaignCreateRequest request, Authentication authentication){
        return managerService.createCampaign(id, request, authentication);
    }

    @PatchMapping("/{campId}/update-results")
    public ResponseEntity<?> updateResults(@PathVariable Long campId, @RequestBody ResultsRequest resultsRequest, Authentication authentication){
        return managerService.updateResults(campId, resultsRequest, authentication);
    }

    @GetMapping("/clients")
    public ResponseEntity<List<ClientListResponse>> getAllClients(Authentication authentication){
        return managerService.getAllClients(authentication);
    }

}
