package com.hfuu.campusqa.agent;

import com.hfuu.campusqa.model.RetrievedChunk;
import com.hfuu.campusqa.service.KnowledgeBaseService;
import com.hfuu.campusqa.util.TextSimilarity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class RetrievalAgent {
    private final KnowledgeBaseService knowledgeBaseService;
    private final int topK;

    public RetrievalAgent(KnowledgeBaseService knowledgeBaseService,
                          @Value("${campus.qa.top-k:3}") int topK) {
        this.knowledgeBaseService = knowledgeBaseService;
        this.topK = topK;
    }

    public List<RetrievedChunk> retrieve(String question, String intent) {
        return knowledgeBaseService.listChunks().stream()
                .map(chunk -> {
                    double score = TextSimilarity.score(question, chunk.getTitle(), chunk.getContent());
                    if (intent != null && !"未知".equals(intent) && chunk.getTitle().contains(intent)) {
                        score = Math.min(1.0, score + 0.15);
                    }
                    return new RetrievedChunk(
                            chunk.getId(),
                            chunk.getTitle(),
                            chunk.getSource(),
                            chunk.getContent(),
                            score
                    );
                })
                .filter(chunk -> chunk.getScore() > 0)
                .sorted(Comparator.comparingDouble(RetrievedChunk::getScore).reversed())
                .limit(topK)
                .toList();
    }
}
