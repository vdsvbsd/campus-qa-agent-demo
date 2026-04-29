package com.hfuu.campusqa.agent;

import com.hfuu.campusqa.model.RetrievedChunk;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.StringJoiner;

@Component
public class AnswerAgent {
    public String generate(String question, String intent, List<RetrievedChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return "知识库中暂时没有检索到与该问题直接相关的内容。建议联系辅导员、学院教学办公室或相关职能部门确认。";
        }

        RetrievedChunk best = chunks.get(0);
        StringBuilder sb = new StringBuilder();
        sb.append("根据校园事务知识库，你的问题属于【").append(intent).append("】类事项。\n\n");
        sb.append("处理建议如下：\n");

        List<String> points = extractUsefulLines(best.getContent());
        if (points.isEmpty()) {
            sb.append("1. ").append(cleanParagraph(best.getContent())).append("\n");
        } else {
            int i = 1;
            for (String point : points) {
                sb.append(i++).append(". ").append(point).append("\n");
            }
        }

        if (chunks.size() > 1) {
            sb.append("\n补充参考：");
            StringJoiner joiner = new StringJoiner("、");
            for (int i = 1; i < chunks.size(); i++) {
                joiner.add("《" + chunks.get(i).getTitle() + "》");
            }
            sb.append(joiner).append("。\n");
        }

        sb.append("\n注意：不同学院、不同学期的具体要求可能会调整，涉及时间节点、材料模板、审批结果时，应以学校或学院最新通知为准。");
        return sb.toString();
    }

    private List<String> extractUsefulLines(String content) {
        if (content == null) return List.of();
        return content.lines()
                .map(String::trim)
                .filter(line -> !line.isBlank())
                .map(line -> line.replaceFirst("^[-*]\\s*", "").replaceFirst("^\\d+[.、]\\s*", ""))
                .filter(line -> line.length() >= 6)
                .limit(6)
                .toList();
    }

    private String cleanParagraph(String content) {
        if (content == null) return "";
        String cleaned = content.replaceAll("\\s+", " ").trim();
        return cleaned.length() > 260 ? cleaned.substring(0, 260) + "..." : cleaned;
    }
}
