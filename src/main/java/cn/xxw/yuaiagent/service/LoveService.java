package cn.xxw.yuaiagent.service;

import cn.xxw.yuaiagent.advisor.MyLogAdvisor;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

import java.util.List;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

@Service
public class LoveService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;
    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";

    /**
     * 初始化ai客户端（对话记忆基于内存）
     * @param dashScopeChatModel
     */
//    public LoveService(ChatModel dashScopeChatModel) {
//        ChatMemory chatMemory = MessageWindowChatMemory.builder().maxMessages(5).build();
//        chatClient=ChatClient.builder(dashScopeChatModel)
//                .defaultSystem(SYSTEM_PROMPT)
//                .defaultAdvisors(
//                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
//                        new MyLogAdvisor())
//                .build();
//    }

    /**
     * 初始化ai客户端（对话记忆基于redis）
     * @param dashScopeChatModel
     */
    public LoveService(ChatModel dashScopeChatModel, ChatMemory redisChatMemory) {
        this.chatMemory = redisChatMemory;
        chatClient=ChatClient.builder(dashScopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(this.chatMemory).build(),
                        new MyLogAdvisor())
                .build();
    }

    /**
     * 基础对话，多轮会话记忆
     * @param message user prompt
     * @param chatId 会话id
     * @return 字符串
     */
    public String doChat(String message,String chatId){
        ChatResponse chatResponse = chatClient.prompt()
                .user(message)
                .advisors(advisorSpec -> advisorSpec
                        .param(CONVERSATION_ID, chatId))
                .call().chatResponse();
        return chatResponse.getResult().getOutput().getText();
    }

    /**
     * 基础对话，格式化输出
     * @param message user prompt
     * @param chatId 会话id
     * @return LoveReport对象
     */
    public LoveReport doChatWithLoveReport(String message,String chatId){
        return chatClient.prompt()
                .user(message)
                .system(SYSTEM_PROMPT+"每次回答要生成恋爱报告，标题为{用户名}，内容为建议列表")
                .advisors(advisorSpec -> advisorSpec
                        .param(CONVERSATION_ID, chatId))
                .call().entity(LoveReport.class);
    }

    public record LoveReport(String title,List<String> content){}
}
