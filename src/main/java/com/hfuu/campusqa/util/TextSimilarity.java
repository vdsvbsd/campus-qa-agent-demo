package com.hfuu.campusqa.util;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TextSimilarity {
    private static final Pattern EN_WORD = Pattern.compile("[a-zA-Z0-9_]+|[\\u4e00-\\u9fa5]");

    private static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "吗", "呢", "啊", "我", "想", "请", "问", "一下", "怎么", "如何",
            "能", "可以", "是否", "一个", "这个", "那个", "在", "和", "或", "及", "与"
    );

    private TextSimilarity() {}

    public static List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        String lower = text.toLowerCase(Locale.ROOT);
        List<String> tokens = new ArrayList<>();
        Matcher matcher = EN_WORD.matcher(lower);
        while (matcher.find()) {
            String t = matcher.group().trim();
            if (!t.isEmpty() && !STOP_WORDS.contains(t)) {
                tokens.add(t);
            }
        }
        // 加入常见校园业务短语，避免中文单字匹配太弱
        String[] phrases = {
                "补考", "缓考", "重修", "选课", "退课", "成绩", "绩点", "学分", "请假", "销假",
                "宿舍", "门禁", "报修", "水电", "校园卡", "挂失", "补办", "图书馆", "借书", "续借",
                "奖学金", "助学金", "贫困认定", "就业", "实习", "三方协议", "档案", "网络", "宽带",
                "考试安排", "四六级", "毕业", "论文", "教务系统", "学生证", "证明"
        };
        for (String phrase : phrases) {
            if (lower.contains(phrase)) {
                tokens.add(phrase);
            }
        }
        return tokens;
    }

    public static double score(String query, String title, String content) {
        List<String> qTokens = tokenize(query);
        List<String> titleTokens = tokenize(title);
        List<String> cTokens = tokenize(content);
        if (qTokens.isEmpty() || (titleTokens.isEmpty() && cTokens.isEmpty())) {
            return 0.0;
        }

        Map<String, Integer> docFreq = new HashMap<>();
        for (String t : titleTokens) {
            docFreq.put(t, docFreq.getOrDefault(t, 0) + 3); // 标题权重更高
        }
        for (String t : cTokens) {
            docFreq.put(t, docFreq.getOrDefault(t, 0) + 1);
        }

        double hit = 0.0;
        double total = 0.0;
        for (String q : qTokens) {
            total += q.length() > 1 ? 1.5 : 1.0;
            if (docFreq.containsKey(q)) {
                hit += (q.length() > 1 ? 1.5 : 1.0) * Math.min(3, docFreq.get(q));
            }
        }

        double normalized = hit / (total * 3.0);
        double phraseBoost = 0.0;
        String all = (title + "\n" + content).toLowerCase(Locale.ROOT);
        String qLower = query.toLowerCase(Locale.ROOT);
        if (all.contains(qLower) && qLower.length() >= 4) {
            phraseBoost += 0.3;
        }
        return Math.min(1.0, normalized + phraseBoost);
    }

    public static String snippet(String content, String question, int maxLen) {
        if (content == null) return "";
        String compact = content.replaceAll("\\s+", " ").trim();
        if (compact.length() <= maxLen) {
            return compact;
        }
        List<String> tokens = tokenize(question);
        int index = 0;
        for (String token : tokens) {
            int i = compact.indexOf(token);
            if (i >= 0) {
                index = Math.max(0, i - maxLen / 4);
                break;
            }
        }
        int end = Math.min(compact.length(), index + maxLen);
        return (index > 0 ? "..." : "") + compact.substring(index, end) + (end < compact.length() ? "..." : "");
    }
}
