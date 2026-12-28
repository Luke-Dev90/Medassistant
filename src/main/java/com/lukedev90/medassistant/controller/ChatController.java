package com.lukedev90.medassistant.controller;

import com.lukedev90.medassistant.dto.ChatRequest;
import com.lukedev90.medassistant.service.AssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final AssistantService assistantService;

    @PostMapping
    public ResponseEntity<String> chat(
            @RequestBody ChatRequest request){
        return ResponseEntity.ok(assistantService.chat(request.prompt(), request.model()));
    }

    //server sent event
    @PostMapping(value = "/stream" , produces = "text/event-stream; charset=UTF-8")
    public Flux<String> chatStream(@RequestBody @Valid ChatRequest request){
        return assistantService.chatStream(request.prompt(), request.model());
    }

    @PostMapping("/explain")
    public ResponseEntity<String> explainCondition(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok( assistantService.explainCondition(request.prompt(), request.model()));
    }

    @PostMapping("/symptoms")
    public ResponseEntity<String> symptomsCondition(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok( assistantService.analyzeSymptoms(request.prompt(), request.model()));
    }

    @PostMapping("/diagnosis")
    public ResponseEntity<String> diagnosisCotWithReasoning(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(assistantService.diagnoseWithReason(request.prompt(),request.model()));
    }

    @PostMapping("/consult")
    public ResponseEntity<String> consult(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(assistantService.consult(request.prompt(), request.model()));
    }
}
