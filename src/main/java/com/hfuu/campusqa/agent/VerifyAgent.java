package com.hfuu.campusqa.agent;

import com.hfuu.campusqa.model.RetrievedChunk;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VerifyAgent {
    private final double minScore;

    public VerifyAgent(@Value("${campus.qa.min-score:0.12}") double minScore) {
        this.minScore = minScore;
    }

    public VerifyResult verify(List<RetrievedChunk> chunks, boolean strict) {
        if (chunks == null || chunks.isEmpty()) {
            return new VerifyResult(false, "未命中知识库内容，无法给出确定答复。");
        }
        double bestScore = chunks.get(0).getScore();
        if (strict && bestScore < minScore) {
            return new VerifyResult(false, "知识库匹配度较低，已触发严格校验，建议转人工确认。");
        }
        if (bestScore < minScore) {
            return new VerifyResult(true, "匹配度较低，回答仅供参考。");
        }
        return new VerifyResult(true, "已通过知识库命中校验。");
    }

    public record VerifyResult(boolean verified, String message) {}
}
