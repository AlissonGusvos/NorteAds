package com.norteads.NorteAds.Management;

import com.norteads.NorteAds.Campaign.Campaign;
import com.norteads.NorteAds.Campaign.CampaignRepository;
import com.norteads.NorteAds.Campaign.Enums.CampStatus;
import com.norteads.NorteAds.Campaign.Results.Request.ResultsRequest;
import com.norteads.NorteAds.Campaign.Results.Results;
import com.norteads.NorteAds.Campaign.Results.ResultsRepository;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.Config.FuncConfig;
import com.norteads.NorteAds.Management.requests.CampaignCreateRequest;
import com.norteads.NorteAds.Management.requests.ClientCreateRequest;
import com.norteads.NorteAds.Management.responses.ClientListResponse;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ManagerService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final CampaignRepository campaignRepository;
    private final FuncConfig funcConfig;
    private final ResultsRepository resultsRepository;

    public ManagerService(UserRepository userRepository, ClientRepository clientRepository, CampaignRepository campaignRepository, FuncConfig funcConfig, ResultsRepository resultsRepository) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.campaignRepository = campaignRepository;
        this.funcConfig = funcConfig;
        this.resultsRepository = resultsRepository;
    }

    /* CRIAR PERFIL DO CLIENTE */
    public ResponseEntity<?> createClientProfile(ClientCreateRequest request, Authentication authentication){
        // 2 CAMADA DE ACESSO
        if (!funcConfig.isManager(authentication.getName())){
            return ResponseEntity.status(403).body("Acesso negado");
        }

        // RESGATAR USUARIO DO GESTOR
        User managerUser = funcConfig.getUserInfos(authentication.getName());

        Client client = new Client();

        // VERIFICAR SE CLIENTE TEM USUARIO
        Optional<User> optionalClientUser = userRepository.findByEmail(request.clientEmail());
        if (optionalClientUser.isPresent()){
            User clientUser = optionalClientUser.get();

            //VINCULAR INFORMACOES CASO EXISTA
            if (clientUser.getUserLevel() == UserLevel.CLIENTE){
                client.setClientUserId(clientUser);
            }
        }

        // CADASTRAR PERFIL CLIENTE
        client.setClientId(funcConfig.generateClintId());
        client.setClientName(request.clientName());
        client.setClientUserEmail(request.clientEmail());
        client.setEnterpriseName(request.enterpriseName());
        client.setManagerId(managerUser);


        clientRepository.save(client);

        return ResponseEntity.status(200).body("Cliente cadastrado");
    }

    /* CRIAR CAMPANHA */
    public ResponseEntity<?> createCampaign(Long id, CampaignCreateRequest request, Authentication authentication){
        // 2 CAMADA DE ACESSO
        if (!funcConfig.isManager(authentication.getName())){
            return ResponseEntity.status(403).body("Acesso negado");
        }

        // RESGATAR USUARIO DO GESTOR
        User managerUser = funcConfig.getUserInfos(authentication.getName());

        Optional<Client> optionalClient = clientRepository.findById(id);
        if (optionalClient.isEmpty()){
            return ResponseEntity.status(400).body("Perfil do cliente não encontrado");
        }
        Client clientProfile = optionalClient.get();

        // VERIFICA SE O CLIENTE É DELE
        if(funcConfig.isYourClient(managerUser.getId(), clientProfile.getClientId()) == false){return ResponseEntity.status(403).body("Cliente não encontrado (managerservice)");}

        Campaign campaign = new Campaign();

        campaign.setCampaignId(funcConfig.generateCampaignId());
        campaign.setClientId(clientProfile);
        campaign.setManagerId(managerUser);
        campaign.setCampStatus(CampStatus.ATIVO);
        campaign.setCampType(request.campType());
        campaign.setCreatedDate(LocalDate.now());
        campaign.setCampName(request.campName());
        campaign.setBudget(request.budget());

        campaignRepository.save(campaign);

        // CRIAR RESULTADOS ZERADOS

        Results results = new Results();

        results.setResultId(funcConfig.generateResultId());
        results.setCampaignId(campaign);
        results.setLeads(0);
        results.setReach(0);
        results.setSpend(BigDecimal.ZERO);
        results.setViews(0);
        results.setClicks(0);

        resultsRepository.save(results);

        return ResponseEntity.status(200).body("Campanha cadastrada");
    }

    /* ATUALIZAR RESULTADOS */
    public ResponseEntity<?> updateResults(Long campaignId, ResultsRequest resultsRequest, Authentication authentication){

        // Verificar existencia da campanha
        Campaign campaign = funcConfig.getCampaignData(campaignId);

        // Resgatar usuário do gestor
        User user = funcConfig.getManagerUserData(authentication.getName());

        // Validando se campanha é do usuário
        if (campaign.getManagerId().getId() != user.getId()){throw new RuntimeException("Algo deu errado");}

        // Pegando resultado
        Results results = funcConfig.getResultData(campaignId);

        // Fazer novos resultados para atualização
        results.setLeads(results.getLeads() + resultsRequest.leads());
        results.setReach(results.getReach() + resultsRequest.reach());
        results.setSpend(results.getSpend().add(resultsRequest.spend()));
        results.setViews(results.getViews() + resultsRequest.views());
        results.setClicks(results.getClicks() + resultsRequest.clicks());

        resultsRepository.save(results);

        return ResponseEntity.status(200).body("Resultados atualizados");
    }

    // Listagens

    /* LISTAR CLIENTES */
    public ResponseEntity<List<ClientListResponse>> getAllClients(Authentication authentication){
        String currentEmail = authentication.getName();
        Optional<User> optionalUser = userRepository.findByEmail(currentEmail);
        if (optionalUser.isEmpty()){throw new RuntimeException("Algo deu errado");}
        User manager = optionalUser.get();

        List<ClientListResponse> clients = clientRepository.findAllByManagerId_Id(manager.getId())
                .stream()
                .map(client -> ClientListResponse.fromEntity(client))
                .toList();

        return ResponseEntity.ok(clients);
    }
}
