package com.lukedev90.medassistant.dto.analysis;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import java.util.List;

public record SymptomAnalysis(
        @JsonPropertyDescription("Lista de sisntomas identificados en la consulta del paciente")
        List<String> identifiedSymptom,
        @JsonPropertyDescription("Posibles condiciones médicas basadas en los sintomas, ordenadas de más a menos problable")
        List<PossibleCondition> possibleConditions,
        @JsonPropertyDescription("Nivel de urgencia general de la situación del paciente")
        Urgency urgencyLevel,
        @JsonPropertyDescription("Recomedación general para el paciente, incluyendo si debe buscar atención médica")
        String recommendation
) {
}
