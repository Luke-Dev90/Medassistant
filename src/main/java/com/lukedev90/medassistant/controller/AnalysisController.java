package com.lukedev90.medassistant.controller;

import com.lukedev90.medassistant.dto.ChatRequest;
import com.lukedev90.medassistant.dto.analysis.ConditionSummary;
import com.lukedev90.medassistant.dto.analysis.QueryClassification;
import com.lukedev90.medassistant.dto.analysis.SymptomAnalysis;
import com.lukedev90.medassistant.service.AnalysisService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analysis")
@RequiredArgsConstructor
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/condition")
    public ResponseEntity<ConditionSummary> analyzeCondition(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(analysisService.summarizeCondition(request.prompt(), request.model()));
    }

    @PostMapping("/conditions")
    public ResponseEntity<List<ConditionSummary>> analyzedConditions(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(analysisService.listRelatedConditions(request.prompt(), request.model()));
    }

    @PostMapping("/symptoms")
    public ResponseEntity<SymptomAnalysis> analyzedSymptoms(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(analysisService.analyzesSymptoms(request.prompt(), request.model()));
    }
    @PostMapping("classify")
    public ResponseEntity<QueryClassification> queryClassificationResponseEntity(@Valid @RequestBody ChatRequest request){
        return ResponseEntity.ok(analysisService.classifyQuery(request.prompt(), request.model()));
    }
}
