package com.lukedev90.medassistant.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.session.advisor.SessionMemoryAdvisor;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@Slf4j
public class MedicalAuditAdvisor implements CallAdvisor, StreamAdvisor {
    @Override
    public @NonNull ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        String userMessage = request.prompt().getUserMessage().getText();
        String conversationId = (String) request.context()
                .getOrDefault(SessionMemoryAdvisor.CONVERSATION_ID, "unknown");
        log.info("AUDIT | conversationID ={} ,pregunta={}", conversationId, userMessage);

        long start = System.currentTimeMillis();
        ChatClientResponse response = chain.nextCall(request);
        long elapsed = System.currentTimeMillis() - start;

        assert response.chatResponse() != null;

        Generation result = response.chatResponse().getResult();
        assert result != null;
        String content = result.getOutput().getText();
        String preview = content != null && content.length() > 100
                ? content.substring(0,100).concat("...")
                : content;

        log.info("AUDIT | conversationId:{} | time:{}ms | response={}",conversationId,elapsed, preview);

        return response;
    }

    @Override
    public @NonNull Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {

        String userMessage = request.prompt().getUserMessage().getText();
        String conversationId = (String) request.context()
                .getOrDefault(SessionMemoryAdvisor.CONVERSATION_ID, "unknown");
        log.info("AUDIT STREAM | conversationID ={} ,pregunta={}", conversationId, userMessage);
        return chain.nextStream(request);
    }

    @Override
    public @NonNull String getName() {
        return "MedicalAuditAdvisor";
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }
}
