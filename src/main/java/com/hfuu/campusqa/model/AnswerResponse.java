package com.hfuu.campusqa.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnswerResponse {
    private String question;
    private String intent;
    private double intentConfidence;
    private String answer;
    private boolean verified;
    private String verifyMessage;
    private List<Citation> citations;
    private LocalDateTime createTime;
}
