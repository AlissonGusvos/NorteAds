package com.norteads.NorteAds.Campaign;

import com.norteads.NorteAds.Campaign.Response.CampaignResponse;
import com.norteads.NorteAds.Campaign.Results.Request.ResultsRequest;
import com.norteads.NorteAds.Campaign.Results.Results;
import com.norteads.NorteAds.Campaign.Results.ResultsRepository;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.Config.FuncConfig;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CampaignService {

    private final ResultsRepository resultsRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final FuncConfig funcConfig;

    public CampaignService(ResultsRepository resultsRepository, ClientRepository clientRepository, CampaignRepository campaignRepository, FuncConfig funcConfig, UserRepository userRepository) {
        this.resultsRepository = resultsRepository;
        this.clientRepository = clientRepository;
        this.campaignRepository = campaignRepository;
        this.funcConfig = funcConfig;
        this.userRepository = userRepository;
    }

    /*public ResponseEntity<?> createResults(Long clientId, Long campId, ResultsRequest resultsRequest, Authentication authentication){
        // VERIFIAR EXISTENCIA DO CLIENTE
        Optional<Client> optionalClient = clientRepository.findById(clientId);
        if (optionalClient.isEmpty()){return ResponseEntity.status(404).body("Cliente não encontrado");}

        // RESGATAR USUARIO DO GERENTE
        Optional<User> optionalUser = userRepository.findByEmail(authentication.getName());
        if (optionalClient.isEmpty()){return ResponseEntity.status(404).body("Usuário não encontrado");}
        User user = optionalUser.get();

        // VERIFICAR SE É CLIENTE
        if (!funcConfig.isYourClient(user.getId(), clientId)){return ResponseEntity.status(403).body("Cliente não encontrado");}

        // VERIFICAR EXISTENCIA DE CAMPANHA
        if (!campaignRepository.existsById(campId)){return ResponseEntity.status(404).body("Campanha não encontrada");}
        Optional<Campaign> optionalCampaign = campaignRepository.findById(campId);
        Campaign campaign = optionalCampaign.get();

        Results results = new Results();

        results.setResultId(generateResultsId());
        results.setCampaignId(campaign);
        results.setLeads(resultsRequest.leads());
        results.setReach(resultsRequest.reach());
        results.setSpend(resultsRequest.spend());
        results.setViews(resultsRequest.views());
        results.setClicks(resultsRequest.clicks());

        resultsRepository.save(results);

        return ResponseEntity.status(200).body("Registrado");
    }*/

    public ResponseEntity<CampaignResponse> getCampaign(Long campId, Authentication authentication){

        // VERIFICAR SE O USUÁRIO É CLIENTE E RESGATAR O PERFIL DE CLIENTE
        if (!clientRepository.existsByClientUserEmail(authentication.getName())){throw new RuntimeException("Perfil de cliente não encontrado");}
        Optional<Client> optionalClient = clientRepository.findByClientUserEmail(authentication.getName());
        Client clientProfile = optionalClient.get();

        // RESGATAR CAMPANHA
        Optional<Campaign> optionalCampaign = campaignRepository.findById(campId);
        if (optionalCampaign.isEmpty()){throw new RuntimeException("Campanha não encontrada");}
        Campaign campaign = optionalCampaign.get();

        // VERIFICAR SE A CAMPANHA PERTENCE A ESSE CLIENTE
        if(!funcConfig.isYourCampaign(campId, clientProfile.getClientId())){throw new RuntimeException("Campanha não existente");}

        // REGATAR RESULTADOS
        List<Results> results = resultsRepository.findByCampaignId(campaign);

        return ResponseEntity.ok(CampaignResponse.fromEntity(campaign, results));

    }

    // COMUM FUNCS
    private Long generateResultsId() {
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while (resultsRepository.existsById(id)) {
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }
        return id;
    }
}