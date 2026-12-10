package com.norteads.NorteAds.Auth;

import com.norteads.NorteAds.Auth.Request.LoginRequest;
import com.norteads.NorteAds.Auth.Request.RegisterRequest;
import com.norteads.NorteAds.Client.Client;
import com.norteads.NorteAds.Client.ClientRepository;
import com.norteads.NorteAds.Config.SecurityConfig;
import com.norteads.NorteAds.User.Type.UserLevel;
import com.norteads.NorteAds.User.User;
import com.norteads.NorteAds.User.UserRepository;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;

import java.net.http.HttpResponse;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SecurityConfig securityConfig;
    private final AuthenticationManager authenticationManager;
    private final ClientRepository clientRepository;

    public AuthService(UserRepository userRepository, SecurityConfig securityConfig, AuthenticationManager authenticationManager, ClientRepository clientRepository) {
        this.userRepository = userRepository;
        this.securityConfig = securityConfig;
        this.authenticationManager = authenticationManager;
        this.clientRepository = clientRepository;
    }

    public ResponseEntity<?> register(RegisterRequest request){

        // CADASTRO DO USUARIO
        Long id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        while(userRepository.existsById(id)){
            id = ThreadLocalRandom.current().nextLong(1000000, 9999999);
        }

        if (userRepository.existsByEmail(request.email())){
            return ResponseEntity.status(403).body("Esse E-mail já está em uso");
        }

        User user = new User();

        user.setEmail(request.email());
        user.setId(id);
        user.setUserLevel(request.userLevel());
        user.setUserName(request.username());

        user.setPassHash(securityConfig.passwordEncoder().encode(request.password()));

        userRepository.save(user);

        // VINCULAR USUARIO CLIENTE COM PERFIL CLIENTE
        if (clientRepository.existsByClientUserEmail(request.email())){
            Client client = clientRepository.findByClientUserEmail(request.email()).get();
            client.setClientUserId(userRepository.findByEmail(request.email()).get());

            clientRepository.save(client);
        }

        return ResponseEntity.status(200).body("Cadastro feito");
    }

    public ResponseEntity<?> login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse){

        // VALIDAÇÃO
        if (!userRepository.existsByEmail(request.email())){
            return ResponseEntity.status(403).body("Usuário não encontrado");
        }
        Optional<User> optionalUser = userRepository.findByEmail(request.email());
        User user = optionalUser.get();

        // VERIFICAÇÃO DE SENHA
        if (!securityConfig.passwordEncoder().matches(request.password(), user.getPassHash())){
            return ResponseEntity.status(403).body("Senha incorreta");
        }

        // CRIAR AUTENTICAÇÃO
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    request.email(),
                    request.password()

            )
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        new HttpSessionSecurityContextRepository()
                .saveContext(context, httpRequest, httpResponse);


        return ResponseEntity.status(200).body("Logado");
    }
}
