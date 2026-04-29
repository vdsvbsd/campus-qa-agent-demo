package com.hfuu.campusqa.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IntentResult {
    /** 例如：教务、考试、宿舍、校园卡、图书馆、奖助学金、网络、就业、未知 */
    private String category;
    /** 0~1，表示意图识别置信度 */
    private double confidence;
}
