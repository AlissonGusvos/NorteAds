package com.norteads.NorteAds.Management;

import com.norteads.NorteAds.Campaign.Campaign;
import com.norteads.NorteAds.Campaign.CampaignRepository;
import com.norteads.NorteAds.Campaign.Enums.CampStatus;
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

    public ManagerService(UserRepository userRepository, ClientRepository clientRepository, CampaignRepository campaignRepository, FuncConfig funcConfig) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.campaignRepository = campaignRepository;
        this.funcConfig = funcConfig;
    }

    /* CRIAR PERFIL DO CLIENTE */
    public ResponseEntity<?> createClientProfile(ClientCreateRequest request, Authentication authentication){
        // 2 CAMADA DE ACESSO
        if (!isManager(authentication.getName())){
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
        client.setClientId(generateId());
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
        if (!isManager(authentication.getName())){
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

        campaign.setCampaignId(generateId());
        campaign.setClientId(clientProfile);
        campaign.setManagerId(managerUser);
        campaign.setCampStatus(CampStatus.ATIVO);
        campaign.setCampType(request.campType());
        campaign.setCreatedDate(LocalDate.now());
        campaign.setCampName(request.campName());
        campaign.setBudget(request.budget());

        campaignRepository.save(campaign);

        return ResponseEntity.status(200).body("Campanha cadastrada");
    }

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

    // FUNÇÕES COMUNS

    private boolean isManager(String userEmail){
        User user = userRepository.findByEmail(userEmail).get();
        UserLevel userLevel = user.getUserLevel();

        if (userLevel == UserLevel.CLIENTE){
            return false;
        }
        else {
            return true;
        }
    }

    private Long generateId(){
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while(clientRepository.existsById(id)){
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }
        return id;
    }
}
