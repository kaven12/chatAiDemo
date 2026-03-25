package com.example.chatAiDemo.service;//package com.example.ragdemo.service;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class QAService {

    private final OpenAiChatModel chatLanguageModel;

    @Value("${ai.model.api-key}")
    private String apiKey;

    @Value("${ai.model.base-url}")
    private String baseUrl;

    public String answer(String question) {
        try {
            // 1. 初始化嵌入模型
            OpenAiEmbeddingModel embeddingModel = OpenAiEmbeddingModel.builder()
                    .baseUrl(baseUrl + "/embeddings")
                    .apiKey(apiKey)
                    .modelName("text-embedding-ada-002")
                    .build();

            // 2. 手动检索：将问题转为向量，调用自定义存储的检索方法
            Embedding questionEmbedding = embeddingModel.embed(question).content();
            List<EmbeddingMatch<TextSegment>> matches = customMilvusEmbeddingStore.findRelevant(
                    questionEmbedding, 5, 0.7
            );

            // 3. 构建提示词（拼接检索结果）
            String context = matches.stream()
                    .map(match -> match.embedded().text())
                    .collect(Collectors.joining("\n"));
            String prompt = "基于以下上下文回答问题：\n" + context + "\n问题：" + question;

            // 4. 调用对话模型生成回答
            String answer = chatLanguageModel.chat(prompt);
            log.info("问题：{}，检索到{}条上下文，回答：{}", question, matches.size(), answer);
            return answer;

        } catch (Exception e) {
            log.error("问答处理失败", e);
            return "问答处理失败：" + e.getMessage();
        }
    }
}