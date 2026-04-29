package com.hfuu.campusqa.controller;

import com.hfuu.campusqa.agent.CampusQaOrchestrator;
import com.hfuu.campusqa.model.AnswerResponse;
import com.hfuu.campusqa.model.QuestionRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/qa")
public class QaController {
    private final CampusQaOrchestrator campusQaOrchestrator;

    public QaController(CampusQaOrchestrator campusQaOrchestrator) {
        this.campusQaOrchestrator = campusQaOrchestrator;
    }

    @PostMapping("/ask")
    public AnswerResponse ask(@Valid @RequestBody QuestionRequest request) {
        return campusQaOrchestrator.ask(request);
    }
}
