package com.example.chataidemo.config;

import com.example.chataidemo.interceptor.CustomHttpLoggingInterceptor;
import dev.langchain4j.model.openai.OpenAiChatModel;
import okhttp3.OkHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class AiModelConfig {

    @Value("${ai.model.base-url}")
    private String baseUrl;

    @Value("${ai.model.api-key}")
    private String apiKey;

    @Value("${ai.model.model-name}")
    private String modelName;

    @Value("${ai.model.temperature}")
    private Double temperature;

    @Value("${ai.model.max-tokens}")
    private Integer maxTokens;

    @Bean
    public OpenAiChatModel chatLanguageModel() {
        // 1. 构造自定义 OkHttpClient，添加拦截器
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .addInterceptor(new CustomHttpLoggingInterceptor()) // 自定义日志拦截器
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // 2. 构建模型时注入自定义 OkHttpClient
        return OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .timeout(Duration.ofMinutes(5))
                .build();
    }

    public static void main(String[] args) {
        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl("https://ark.cn-beijing.volces.com/api/v3")
                .apiKey("589651f5-09cf-4b39-b353-4bdc46e75cff")
                .modelName("doubao-seed-2-0-pro-260215")
                .temperature(0.1)
                .maxTokens(2000)
                .timeout(Duration.ofMinutes(5))
                .build();
        String answer = model.chat("Say 'Hello World'");
        System.out.println(answer); // Hello World
    }
}