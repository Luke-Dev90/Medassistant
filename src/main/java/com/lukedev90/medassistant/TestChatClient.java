package com.lukedev90.medassistant;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Objects;

//@Component
@RequiredArgsConstructor
public class TestChatClient implements CommandLineRunner {
    private final ChatClient chatClient;

    @Override
    public void run(String... args) throws Exception {
        String response = chatClient
                .prompt("Que es la fiebre")
                .call()
                .content();
        System.out.println(response);
    }
}
