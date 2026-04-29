package com.hfuu.campusqa.agent;

import com.hfuu.campusqa.model.*;
import com.hfuu.campusqa.util.TextSimilarity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CampusQaOrchestrator {
    private final IntentAgent intentAgent;
    private final RetrievalAgent retrievalAgent;
    private final AnswerAgent answerAgent;
    private final VerifyAgent verifyAgent;

    public CampusQaOrchestrator(IntentAgent intentAgent,
                                RetrievalAgent retrievalAgent,
                                AnswerAgent answerAgent,
                                VerifyAgent verifyAgent) {
        this.intentAgent = intentAgent;
        this.retrievalAgent = retrievalAgent;
        this.answerAgent = answerAgent;
        this.verifyAgent = verifyAgent;
    }

    public AnswerResponse ask(QuestionRequest request) {
        String question = request.getQuestion().trim();

        // 1. 意图识别 Agent
        IntentResult intent = intentAgent.classify(question);

        // 2. 检索 Agent：从本地知识库召回相关内容
        List<RetrievedChunk> chunks = retrievalAgent.retrieve(question, intent.getCategory());

        // 3. 校验 Agent：避免无依据回答
        VerifyAgent.VerifyResult verifyResult = verifyAgent.verify(chunks, request.isStrict());

        // 4. 回答 Agent：基于知识库生成最终回复
        String answer;
        if (!verifyResult.verified()) {
            answer = "我没有在当前校园事务知识库中找到足够可靠的依据，因此不建议直接给出确定答案。" +
                    "你可以补充更多关键词，或联系辅导员、学院办公室、教务处等部门确认。";
        } else {
            answer = answerAgent.generate(question, intent.getCategory(), chunks);
        }

        List<Citation> citations = chunks.stream()
                .map(chunk -> new Citation(
                        chunk.getTitle(),
                        chunk.getSource(),
                        round(chunk.getScore()),
                        TextSimilarity.snippet(chunk.getContent(), question, 120)
                ))
                .toList();

        return AnswerResponse.builder()
                .question(question)
                .intent(intent.getCategory())
                .intentConfidence(round(intent.getConfidence()))
                .answer(answer)
                .verified(verifyResult.verified())
                .verifyMessage(verifyResult.message())
                .citations(citations)
                .createTime(LocalDateTime.now())
                .build();
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }
}
