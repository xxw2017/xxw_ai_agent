package cn.xxw.yuaiagent.service;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveServiceTest {

    @Resource
    LoveService loveService;
    @Test
    void doChat() {
        String message1 = "你好，我是熊十三";
        String chatId = UUID.randomUUID().toString();
        loveService.doChat(message1,chatId);

        String message2 = "我的另一半是猪儿淇";
        loveService.doChat(message2,chatId);

        String message3 = "我叫什么名字？我喜欢谁？帮我回忆一下";
        loveService.doChat(message3,chatId);
    }

    @Test
    void doChatWithLoveReport() {
        String message1 = "你好，我是熊十三，我该如何增进和猪儿淇的感情？";
        String chatId = UUID.randomUUID().toString();
        loveService.doChatWithLoveReport(message1, chatId);
        String message2 = "还有其他的方式吗";
        loveService.doChatWithLoveReport(message2, chatId);
    }
}