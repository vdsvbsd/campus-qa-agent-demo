package com.hfuu.campusqa.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QuestionRequest {
    @NotBlank(message = "问题不能为空")
    private String question;

    /**
     * 是否启用严格校验。true 时，如果知识库匹配度低，会拒答并提示人工渠道。
     */
    private boolean strict = true;
}
