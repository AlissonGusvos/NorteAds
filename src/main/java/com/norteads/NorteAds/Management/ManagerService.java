package com.norteads.NorteAds.Management;

import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.Management.requests.ClientCreateRequest;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ManagerService {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;

    public ManagerService(UserRepository userRepository, ClientRepository clientRepository) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
    }

    public ResponseEntity<?> createClientProfile(ClientCreateRequest request, Authentication authentication){
        // 2 CAMADA DE ACESSO
        if (!isManager(authentication.getName())){
            return ResponseEntity.status(403).body("Acesso negado");
        }

        // RESGATAR USUARIO DO GESTOR
        User managerUser = getUserInfos(authentication.getName());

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

    // FUNÇÕES COMUNS

    private User getUserInfos(String email){
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()){
            throw new RuntimeException("Usuário não encontrado");
        }
        User user = optionalUser.get();
        return user;
    }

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
