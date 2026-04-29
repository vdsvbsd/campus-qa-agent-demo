package com.hfuu.campusqa.controller;

import com.hfuu.campusqa.model.RetrievedChunk;
import com.hfuu.campusqa.service.KnowledgeBaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
    private final KnowledgeBaseService knowledgeBaseService;

    public KnowledgeController(KnowledgeBaseService knowledgeBaseService) {
        this.knowledgeBaseService = knowledgeBaseService;
    }

    @GetMapping("/chunks")
    public List<RetrievedChunk> chunks() {
        return knowledgeBaseService.listChunks();
    }

    @PostMapping("/reload")
    public Map<String, Object> reload() {
        knowledgeBaseService.reload();
        return Map.of(
                "success", true,
                "message", "知识库已重新加载",
                "count", knowledgeBaseService.listChunks().size()
        );
    }
}
