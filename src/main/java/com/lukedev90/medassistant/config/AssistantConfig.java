package com.lukedev90.medassistant.config;

import com.lukedev90.medassistant.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class AssistantConfig {

    @Value("classpath:prompts/system-prompt.st")
    private Resource systemPromptResource;

    private final AppointmentSearchTool appointmentSearchTool;
    private final DoctorInfoTool doctorInfoTool;
    private final PatientInfoTool patientInfoTool;
    private final DrugInfoTool drugInfoTool;
    private final AppointmentBookingTool appointmentBookingTool;
    private final SessionMemoryAdvisor sessionMemoryAdvisor;

    @Bean("geminiClient")
    ChatClient geminiClient(GoogleGenAiChatModel chatModel) throws IOException {
        return ChatClient.builder(chatModel)
                .defaultSystem(generateSystemPrompt())
                .defaultTools(appointmentSearchTool,doctorInfoTool,patientInfoTool,drugInfoTool,appointmentBookingTool)
                .defaultAdvisors( sessionMemoryAdvisor)
                .build();
    }

    @Bean("ollamaClient")
    ChatClient ollamaClient(OllamaChatModel chatModel) throws IOException {
        return ChatClient.builder(chatModel)
                .defaultSystem(generateSystemPrompt())
                .defaultTools(appointmentSearchTool,doctorInfoTool,patientInfoTool,drugInfoTool,appointmentBookingTool)
                .defaultAdvisors(sessionMemoryAdvisor)
                .build();
    }

    private String generateSystemPrompt() throws IOException {
        return systemPromptResource.getContentAsString(StandardCharsets.UTF_8)
                .replace("{currentDate}", LocalDate.now().toString());
    }
}
