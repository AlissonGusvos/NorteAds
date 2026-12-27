package com.norteads.NorteAds.Config;

import com.norteads.NorteAds.Campaign.Campaign;
import com.norteads.NorteAds.Campaign.CampaignRepository;
import com.norteads.NorteAds.Campaign.Results.Results;
import com.norteads.NorteAds.Campaign.Results.ResultsRepository;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Configuration
public class FuncConfig {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final ResultsRepository resultsRepository;

    public FuncConfig(ClientRepository clientRepository, UserRepository userRepository, CampaignRepository campaignRepository, ResultsRepository resultsRepository) {
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
        this.resultsRepository = resultsRepository;
    }

    public User getUserInfos(String email){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()){
            throw new RuntimeException("Usuário não encontrado");
        }
        User user = optionalUser.get();
        return user;
    }

    public boolean isYourClient(Long managerId, Long clientId){
        Optional<Client> optionalClient = clientRepository.findById(clientId);
        if (optionalClient.isEmpty()){
            return false;
        }
        Client client = optionalClient.get();

        Optional<User> optionalUser = userRepository.findById(managerId);
        if (optionalUser.isEmpty()){
            return false;
        }
        User user = optionalUser.get();

        if (user.getUserLevel().equals(UserLevel.CLIENTE)){
            return false;
        }

        if (user.getId().equals(client.getManagerId().getId())){
            return true;
        }
        else {
            return false;
        }
    }

    public boolean isYourCampaign(Long campId, Long clientId){
        Optional<Campaign> optionalCampaign = campaignRepository.findById(campId);
        if (optionalCampaign.isEmpty()){return false;}
        Campaign campaign = optionalCampaign.get();

        if (campaign.getClientId().getClientId() == clientId){return true;}
        else {return false;}
    }

    public boolean isManager(String userEmail){
        User user = userRepository.findByEmail(userEmail).get();
        UserLevel userLevel = user.getUserLevel();

        if (userLevel == UserLevel.CLIENTE){
            return false;
        }
        else {
            return true;
        }
    }

    /* GERAÇÃO DE ID's */

    public Long generateClintId(){
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while(clientRepository.existsById(id)){
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }
        return id;
    }

    public Long generateCampaignId(){
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while(campaignRepository.existsById(id)){
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }
        return id;
    }

    public Long generateResultId(){
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while(resultsRepository.existsById(id)){
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }
        return id;
    }

    /* Resgate de informações */

    public Campaign getCampaignData(Long campaignId){
        Optional<Campaign> optionalCampaign = campaignRepository.findById(campaignId);
        if (optionalCampaign.isEmpty()){throw new RuntimeException("Campanha não encontrada");}
        Campaign campaign = optionalCampaign.get();

        return campaign;
    }

    public User getUserData(String email){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()){throw new RuntimeException("Usuário não encontrado");}
        User user = optionalUser.get();

        return user;
    }

    public User getManagerUserData(String email){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()){throw new RuntimeException("Usuário não encontrado");}
        User user = optionalUser.get();

        // Validação para saber se é gestor
        if (!isManager(email)){throw new RuntimeException("Algo deu errado");}
        return user;
    }

    public Results getResultData(Long campaignId){

        Optional<Results> optionalResults = resultsRepository.findByCampaignId_CampaignId(campaignId);
        if (optionalResults.isEmpty()){throw new RuntimeException("Resultado não encontrado");}
        Results results = optionalResults.get();

        return results;

    }

}
