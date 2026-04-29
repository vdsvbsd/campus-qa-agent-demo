package com.hfuu.campusqa.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedChunk {
    private String id;
    private String title;
    private String source;
    private String content;
    private double score;
}
