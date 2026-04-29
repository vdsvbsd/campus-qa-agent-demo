# 校园事务问答 Agent Demo

这是一个可直接运行的 Spring Boot 本地版校园事务问答 Agent，适合课程设计、比赛申报、Agent 成果填写或毕业设计扩展。

## 1. 项目特点

- 意图识别 Agent：判断问题属于教务、考试、宿舍、校园卡、图书馆、奖助学金、网络、就业等哪类事务。
- 知识检索 Agent：从本地 Markdown 知识库中召回相关内容。
- 回答生成 Agent：根据召回内容生成结构化答复。
- 可信校验 Agent：低匹配度时拒答，降低“胡编”风险。
- 前端页面：内置 `index.html`，启动后即可访问。
- 0 外部大模型 token：默认不依赖任何外部 AI API，便于本地演示和答辩。

## 2. 运行环境

- JDK 17+
- Maven 3.8+
- IntelliJ IDEA 或 Eclipse

## 3. 启动方式

```bash
mvn spring-boot:run
```

启动后访问：

```text
http://localhost:8080
```

## 4. API 测试

### 问答接口

```http
POST /api/qa/ask
Content-Type: application/json

{
  "question": "校园卡丢了怎么挂失和补办？",
  "strict": true
}
```

### 查看知识库切片

```http
GET /api/knowledge/chunks
```

### 重新加载知识库

```http
POST /api/knowledge/reload
```

## 5. 修改知识库

知识库文件位置：

```text
src/main/resources/knowledge/campus_guide.md
```

你可以把里面的示例内容替换成学校真实通知、教务规定、宿舍管理规定、图书馆规则等。修改后重启项目，或调用 `/api/knowledge/reload`。

## 6. 可写进申报表的成果描述

我构建了一个校园事务问答 Agent，用于解决学生查询教务、宿舍、校园卡、图书馆、奖助学金、网络和就业信息时入口分散、人工咨询重复的问题。系统采用多 Agent 协同流程，包括意图识别 Agent、知识检索 Agent、回答生成 Agent 和可信校验 Agent。用户提出问题后，系统先判断事务类别，再从本地校园知识库中召回相关制度或流程，随后生成结构化答复，并根据知识库匹配度决定是否直接回答或转人工确认。该方案默认不依赖外部大模型，能够做到零 token 成本运行，也可后续接入大模型提升语言表达能力。目前 Demo 已实现前后端完整闭环，支持常见校园事务问答、知识来源展示和低置信度拒答机制，可有效降低学生查找信息成本，并减少辅导员和学院办公室的重复咨询压力。
