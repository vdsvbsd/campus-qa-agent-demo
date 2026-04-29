package com.hfuu.campusqa.service;

import com.hfuu.campusqa.model.RetrievedChunk;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class KnowledgeBaseService {
    private final List<RetrievedChunk> chunks = new ArrayList<>();

    @PostConstruct
    public void init() {
        reload();
    }

    public synchronized void reload() {
        chunks.clear();
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources("classpath:knowledge/*.md");
            for (Resource resource : resources) {
                loadMarkdown(resource);
            }
            log.info("知识库加载完成，共 {} 个知识片段", chunks.size());
        } catch (Exception e) {
            log.error("知识库加载失败", e);
            throw new IllegalStateException("知识库加载失败：" + e.getMessage(), e);
        }
    }

    public List<RetrievedChunk> listChunks() {
        return List.copyOf(chunks);
    }

    private void loadMarkdown(Resource resource) throws Exception {
        String filename = resource.getFilename() == null ? "unknown.md" : resource.getFilename();
        StringBuilder all = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                all.append(line).append("\n");
            }
        }
        splitMarkdown(filename, all.toString());
    }

    /**
     * 简单按二级/三级标题切分知识库，适合课程设计和毕设 Demo。
     */
    private void splitMarkdown(String source, String markdown) {
        String[] lines = markdown.split("\\R");
        String currentTitle = "未命名知识片段";
        StringBuilder currentContent = new StringBuilder();

        for (String line : lines) {
            if (line.startsWith("## ") || line.startsWith("### ")) {
                saveChunk(source, currentTitle, currentContent.toString());
                currentTitle = line.replaceFirst("^#+\\s*", "").trim();
                currentContent = new StringBuilder();
            } else {
                currentContent.append(line).append("\n");
            }
        }
        saveChunk(source, currentTitle, currentContent.toString());
    }

    private void saveChunk(String source, String title, String content) {
        String cleaned = content == null ? "" : content.trim();
        if (cleaned.length() < 20) return;
        chunks.add(new RetrievedChunk(
                UUID.randomUUID().toString(),
                title,
                source,
                cleaned,
                0.0
        ));
    }
}
