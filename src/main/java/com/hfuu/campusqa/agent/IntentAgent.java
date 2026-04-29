package com.hfuu.campusqa.agent;

import com.hfuu.campusqa.model.IntentResult;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class IntentAgent {
    private final Map<String, String[]> rules = new LinkedHashMap<>();

    public IntentAgent() {
        rules.put("教务", new String[]{"教务", "选课", "退课", "成绩", "绩点", "学分", "重修", "缓考", "补考", "学籍", "证明", "学生证"});
        rules.put("考试", new String[]{"考试", "考场", "四六级", "期末", "期中", "准考证", "监考", "作弊", "缺考"});
        rules.put("宿舍", new String[]{"宿舍", "寝室", "门禁", "报修", "水电", "空调", "换寝", "晚归", "维修"});
        rules.put("校园卡", new String[]{"校园卡", "饭卡", "一卡通", "挂失", "补办", "充值", "消费", "余额"});
        rules.put("图书馆", new String[]{"图书馆", "借书", "还书", "续借", "逾期", "自习", "座位", "文献", "数据库"});
        rules.put("奖助学金", new String[]{"奖学金", "助学金", "贫困", "困难认定", "勤工助学", "贷款", "补助"});
        rules.put("网络", new String[]{"网络", "宽带", "校园网", "wifi", "WiFi", "上网", "认证", "断网"});
        rules.put("就业", new String[]{"就业", "实习", "三方", "协议", "档案", "派遣", "招聘", "简历", "毕业去向"});
    }

    public IntentResult classify(String question) {
        String q = question == null ? "" : question.toLowerCase();
        String bestCategory = "未知";
        int bestHit = 0;
        int bestRuleCount = 1;

        for (Map.Entry<String, String[]> entry : rules.entrySet()) {
            int hit = 0;
            for (String kw : entry.getValue()) {
                if (q.contains(kw.toLowerCase())) {
                    hit++;
                }
            }
            if (hit > bestHit) {
                bestHit = hit;
                bestRuleCount = entry.getValue().length;
                bestCategory = entry.getKey();
            }
        }

        double confidence = bestHit == 0 ? 0.2 : Math.min(0.95, 0.45 + bestHit * 0.18 + (double) bestHit / bestRuleCount);
        return new IntentResult(bestCategory, confidence);
    }
}
