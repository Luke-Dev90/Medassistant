package com.lukedev90.medassistant.config;

import org.springframework.ai.session.*;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {

    @Bean
    SessionService sessionService(SessionRepository sessionRepository){
        return DefaultSessionService.builder()
                .sessionRepository(sessionRepository)
                //.sessionRepository(InMemorySessionRepository.builder().build())
                .build();
    }

    @Bean
    SessionMemoryAdvisor sessionMemoryAdvisor(SessionService sessionService){
        return SessionMemoryAdvisor.builder(sessionService)
                .eventFilter(EventFilter.lastN(10))
                .build();
    }
}
