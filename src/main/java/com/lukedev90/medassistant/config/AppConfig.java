package com.lukedev90.medassistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class AppConfig {
    @Bean
    public RestClient openFdaClient(){
        return RestClient.builder()
                .baseUrl("http://api.fda.gov")
                .build();
    }
}
