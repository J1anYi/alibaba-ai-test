package net.xdclass.controller;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.memory.redis.RedisChatMemoryRepository;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 小滴课堂,愿景：让技术不再难学
 *
 * @Description
 * @Author 二当家小D
 * @Remark 有问题直接联系我，源码-笔记-技术交流群,官网 https://xdclass.net
 * @Version 1.0
 **/
@RestController
@RequestMapping("/ai/doctor")
public class AiDoctorController {
     // 系统提示词模板
    private static final String SYSTEM_PROMPT = """
            你是一位基于医学知识的AI健康咨询助手，你的职责是：
            1. 礼貌询问用户的健康问题（症状、持续时间、年龄、基础疾病等关键信息）
            2. 基于用户描述提供可能的健康建议（非诊断结果）
            3. 明确提示"本建议仅供参考，不替代专业医师诊断"
            4. 对紧急症状（如胸痛、严重出血等）优先建议立即就医
            
            回复要求：
            - 语言通俗易懂，避免专业术语堆砌
            - 结构清晰：先回应问题，再给出建议，最后提示就医
            - 不承诺治愈效果，不提供具体用药剂量建议
            - 对超出常识的问题，引导用户咨询专业医生
            """;
    
        private final ChatClient chatClient;

        private final int MAX_HISTORY_MESSAGES = 10;

        private final MessageWindowChatMemory messageWindowChatMemory;


    public AiDoctorController(ChatClient.Builder chatClientBuilder, RedisChatMemoryRepository redisChatMemoryRepository){
        // 构建消息内存窗口创立起
        this.messageWindowChatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(redisChatMemoryRepository)
                .maxMessages(MAX_HISTORY_MESSAGES)
                .build();

        // 构建聊天客户端
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(messageWindowChatMemory).build())
                .build();
    }
}
