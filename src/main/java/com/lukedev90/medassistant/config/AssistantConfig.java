package com.lukedev90.medassistant.config;

import com.lukedev90.medassistant.tools.*;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chroma.vectorstore.ChromaApi;
import org.springframework.ai.chroma.vectorstore.ChromaVectorStore;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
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
    private final MedicalAuditAdvisor medicalAuditAdvisor;

    @Bean("geminiClient")
    ChatClient geminiClient(
            GoogleGenAiChatModel chatModel,
            @Qualifier("googleVectorStore") VectorStore vectorStore
    ) throws IOException {
        return ChatClient.builder(chatModel)
                .defaultSystem(generateSystemPrompt())
                .defaultTools(appointmentSearchTool,doctorInfoTool,patientInfoTool,drugInfoTool,appointmentBookingTool)
                .defaultAdvisors(
                        //config vector store
                        defineQuestionAnswerAdvisor(vectorStore,0.7,3),
                        medicalAuditAdvisor

                )
                .build();
    }

    @Bean("ollamaClient")
    ChatClient ollamaClient(
            OllamaChatModel chatModel,
            @Qualifier("ollamaVectorStore") VectorStore vectorStore
            ) throws IOException {
        return ChatClient.builder(chatModel)
                .defaultSystem(generateSystemPrompt())
                .defaultTools(appointmentSearchTool,doctorInfoTool,patientInfoTool,drugInfoTool,appointmentBookingTool)
                .defaultAdvisors(
                        defineQuestionAnswerAdvisor(vectorStore,0.7,3)
                        ,medicalAuditAdvisor
                )
                .build();
    }

    private String generateSystemPrompt() throws IOException {
        return systemPromptResource.getContentAsString(StandardCharsets.UTF_8)
                .replace("{currentDate}", LocalDate.now().toString());
    }

    @Bean("googleVectorStore")
    VectorStore googleVectorStore(
           @Qualifier("googleGenAiTextEmbedding") EmbeddingModel embeddingModel,
            ChromaApi chromaApi){
        return ChromaVectorStore.builder(chromaApi,embeddingModel)
                .collectionName("medassistant_google")
                .initializeSchema(true)
                .build();
    }

    @Bean("ollamaVectorStore")
    VectorStore ollamaVectorStore(
            @Qualifier("ollamaEmbeddingModel") EmbeddingModel embeddingModel,
            ChromaApi chromaApi){
        return ChromaVectorStore.builder(chromaApi,embeddingModel)
                .collectionName("medassistant_ollama")
                .initializeSchema(true)
                .build();
    }

    private QuestionAnswerAdvisor defineQuestionAnswerAdvisor(
            VectorStore vectorStore, double similarity, int topK
    ) {
        return QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder()
                        .similarityThreshold(similarity).topK(topK)
                        .build())
                .build();
    }

    @Bean
    ChromaApi chromaApi(@Value("${spring.ai.vectorstore.chroma.url}") String chromaUrl){
        return ChromaApi.builder().baseUrl(chromaUrl).build();
    }

}
