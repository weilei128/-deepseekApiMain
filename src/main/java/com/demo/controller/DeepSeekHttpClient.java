package com.demo.controller;

import com.theokanning.openai.service.OpenAiService;
import com.theokanning.openai.completion.chat.*;

import java.time.Duration;

public class DeepSeekHttpClient {
    public static void main(String[] args) {
//        // 1. 从环境变量安全获取API密钥
//        String apiKey = System.getenv("DEEPSEEK_API_KEY");
//        // 2. 创建服务，关键是指定DeepSeek的API地址
//        OpenAiService service = new OpenAiService(apiKey, Duration.ofSeconds(60));
//        // 注意：这里显式设置了DeepSeek的API地址
//        service.setBaseUrl("https://api.deepseek.com/v1");
//
//        // 3. 构建请求
//        ChatCompletionRequest request = ChatCompletionRequest.builder()
//                .model("deepseek-chat") // 指定DeepSeek模型
//                .message(new ChatMessage("user", "用Java写一个Hello World程序"))
//                .build();
//
//        // 4. 发送请求并获取响应
//        ChatCompletionResult result = service.createChatCompletion(request);
//        System.out.println(result.getChoices().get(0).getMessage().getContent());




    }
}
