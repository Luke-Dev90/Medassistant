package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.config.ClientResolve;
import com.lukedev90.medassistant.dto.analysis.ConditionSummary;
import com.lukedev90.medassistant.dto.analysis.QueryClassification;
import com.lukedev90.medassistant.dto.analysis.SymptomAnalysis;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class AnalysisServiceImpl implements AnalysisService{

    private final ClientResolve clientResolve;

    @Value("classpath:prompts/structured-analysis.st")
    private Resource structuredAnalysisPrompt;

    private PromptTemplate structuredAnalysisTemplate;

    @PostConstruct
    void init() {
        structuredAnalysisTemplate = new PromptTemplate(structuredAnalysisPrompt);
    }

    @Override
    public ConditionSummary summarizeCondition(String condition, String model) {
        log.info("Analisis estructurado de condicion: {} , modelo {}", condition,model);

        return clientResolve.resolve(model)
                .prompt()
                .user("Proporcina un resumen medico educativo sobre: " + condition)
                .call()
                .entity(ConditionSummary.class);
    }

    @Override
    public List<ConditionSummary> listRelatedConditions(String symptoms, String model) {
        log.info("Listado de condiciones relacionadas - modelo: {}", model);
        return clientResolve.resolve(model)
                .prompt()
                .user("Listá las 3 condiciones médicas más probables " +
                        "para estos sintomas: " + symptoms)
                .call()
                .entity(new ParameterizedTypeReference<>() {
                });
    }

    @Override
    public SymptomAnalysis analyzesSymptoms(String symptoms, String model) {
        String message = structuredAnalysisTemplate.render(
                Map.of("sintomas", symptoms)
        );

        return clientResolve.resolve(model)
                .prompt()
                .user(message)
                .call()
                .entity(SymptomAnalysis.class);
    }

    @Override
    public QueryClassification classifyQuery(String query, String model) {
        return clientResolve.resolve(model)
                .prompt()
                .user("Clasificá la siguiente consulta de un paciente. " +
                        "Determiná qué tipo de consulta es y explicá brevemente por qué.\n" +
                        "Consulta del paciente: \"" + query + "\"")
                .call()
                .entity(QueryClassification.class);
    }

}
