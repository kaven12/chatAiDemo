package com.example.chataidemo.interceptor;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;

public class CustomHttpLoggingInterceptor implements Interceptor {
    private static final Logger log = LoggerFactory.getLogger(CustomHttpLoggingInterceptor.class);

    @Override
    public Response intercept(Chain chain) throws IOException {
        // 1. 打印请求信息
        Request request = chain.request();
        long startTime = System.currentTimeMillis();

        log.info("=== 发送 HTTP 请求 ===");
        log.info("请求方法: {}", request.method());
        log.info("请求URL: {}", request.url());
        log.info("请求头: {}", request.headers());

        // 打印请求体（注意：POST/PUT 请求的 body 只能读取一次，需复制）
        if (request.body() != null && request.body().contentType() != null) {
            String requestBody = request.body().toString();
            // 敏感字段脱敏（示例：隐藏 API Key）
            requestBody = requestBody.replaceAll("\"apiKey\":\"[^\"]+\"", "\"apiKey\":\"***\"");
            log.info("请求体: {}", requestBody);
        }

        // 2. 执行请求
        Response response = chain.proceed(request);
        long duration = System.currentTimeMillis() - startTime;

        // 3. 打印响应信息
        log.info("=== 收到 HTTP响应 (耗时: {}ms) ===", duration);
        log.info("响应状态码: {}", response.code());
        log.info("响应头: {}", response.headers());

        // 打印响应体（同样需要复制，避免影响后续读取）
        ResponseBody responseBody = response.body();
        if (responseBody != null) {
            String responseContent = responseBody.string();
            log.info("响应体: {}", responseContent);
            // 重新构造响应体返回，否则后续流程无法读取
            return response.newBuilder()
                    .body(ResponseBody.create(responseContent, responseBody.contentType()))
                    .build();
        }

        return response;
    }
}
