package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.config.ClientResolve;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.MemoryAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;


import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AssistantServiceImpl implements AssistantService {

    
    private final ClientResolve clientResolve;
    private final SessionMemoryAdvisor sessionMemoryAdvisor;

    @Value("classpath:prompts/explain-condition.st")
    private Resource explainConditionPrompt;

    @Value("classpath:prompts/symptom-analysis.st")
    private Resource explainAnalysisPrompt;

    @Value("classpath:prompts/diagnosis-cot.st")
    private Resource diagnosisWithReasonPrompt;

    @Value("classpath:prompts/consultation.st")
    private Resource consultationPrompt;

    private PromptTemplate diagnosisWithReasonTemplate;
    private PromptTemplate symptomAnalysisTemplate;
    private PromptTemplate explainConditionTemplate;
    private PromptTemplate consultationTemplate;

    @PostConstruct
    void init(){
        symptomAnalysisTemplate = new PromptTemplate(explainAnalysisPrompt);
        explainConditionTemplate = new PromptTemplate(explainConditionPrompt);
        diagnosisWithReasonTemplate = new PromptTemplate(diagnosisWithReasonPrompt);
        consultationTemplate = new PromptTemplate(consultationPrompt);
    }
    
    @Override
    public String chat(String prompt, String model,Long userId,String role) {
        log.info("Chat request - model: {}, userId={}", model, userId);
        return clientResolve.resolve(model)
                .prompt(prompt)
                .toolContext( Map.of("userId",userId, "role",role))
                .advisors( a ->
                        a.advisors(sessionMemoryAdvisor)
                        .param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)
                        ))
                .call()
                .content();
    }

    @Override
    public Flux<String> chatStream(String prompt, String model, Long userId, String role) {
        log.info("Chat stream request - model: {}", model );
        return clientResolve.resolve(model)
                .prompt(prompt)
                .advisors( a ->
                            a.advisors(sessionMemoryAdvisor)
                            .param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)
                         ))
                .stream()
                .content();
    }

    @Override
    public String explainCondition(String condition, String model, Long userId) {
        log.info("Explain request - condicion : {}, model: {} ", condition,model);

        String message = explainConditionTemplate.render(Map.of("condicion", condition));
        return clientResolve.resolve(model)
                .prompt(message)
                .advisors( a-> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)))
                .call().content();
    }

    @Override
    public String analyzeSymptoms(String symptoms, String model, Long userId) {
        String message = symptomAnalysisTemplate.render(Map.of("sintomas", symptoms));
        return clientResolve.resolve(model)
                .prompt(message)
                .advisors( a-> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)))
                .call().content();
    }

    @Override
    public String diagnoseWithReason(String symptoms, String model, Long userId) {
        String message = diagnosisWithReasonTemplate.render(Map.of("sintomas", symptoms));
        return clientResolve.resolve(model)
                .prompt(message)
                .advisors( a-> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)))
                .call().content();
    }

    @Override
    public String consult(String query, String model, Long userId) {
        String message = consultationTemplate.render(Map.of("consulta",query));
        return clientResolve.resolve(model)
                .prompt(message)
                .advisors( a-> a.param(SessionMemoryAdvisor.SESSION_ID_CONTEXT_KEY , String.valueOf(userId)))
                .call().content();
    }
}
