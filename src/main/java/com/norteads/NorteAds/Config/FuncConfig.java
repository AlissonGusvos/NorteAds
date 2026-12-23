package com.norteads.NorteAds.Config;

import com.norteads.NorteAds.Campaign.CampaignRepository;
import com.norteads.NorteAds.Campaign.Results.ResultsRepository;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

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


}
