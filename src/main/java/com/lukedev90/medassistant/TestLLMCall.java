package com.lukedev90.medassistant;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Objects;

//@Component
@RequiredArgsConstructor
public class TestLLMCall implements CommandLineRunner {
    private final ChatModel chatModel;

    @Override
    public void run(String... args) throws Exception {
        ChatResponse response = chatModel.call( new Prompt("explicame en 2 oraciones que es la presion arterial"));
        String content = Objects.requireNonNull(response.getResult().getOutput().getText());
        System.out.println("=== RESPONSE ===");
        System.out.println(content);

        System.out.println("=== METADATA ===");
        System.out.println("Modelo: " +
                response.getMetadata().getModel());

        System.out.println("=== Tokens de entrada ===");
        System.out.println("Tokens de entrada: " +
                response.getMetadata().getUsage().getPromptTokens());

        System.out.println("=== Token salida ===");
        System.out.println(response.getMetadata().getUsage().getCompletionTokens());

        System.out.println("Tokens totales: " +
                response.getMetadata().getUsage().getTotalTokens());

        System.out.println("Finish reason " +
                response.getResult().getMetadata().getFinishReason());
    }
}
