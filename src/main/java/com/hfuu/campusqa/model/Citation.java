package com.hfuu.campusqa.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Citation {
    private String title;
    private String source;
    private double score;
    private String snippet;
}
