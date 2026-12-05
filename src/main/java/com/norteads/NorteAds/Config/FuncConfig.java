package com.norteads.NorteAds.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ThreadLocalRandom;

@Configuration
public class FuncConfig {

    @Bean
    public Integer generateAccountNumber(){
        return ThreadLocalRandom.current().nextInt(10000, 99999);
    }

}
