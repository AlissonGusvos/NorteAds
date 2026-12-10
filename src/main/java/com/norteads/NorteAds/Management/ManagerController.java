package com.norteads.NorteAds.Management;

import com.norteads.NorteAds.Management.requests.ClientCreateRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
