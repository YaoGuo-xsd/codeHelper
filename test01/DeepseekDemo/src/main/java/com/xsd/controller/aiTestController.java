package com.xsd.controller;

import com.xsd.pojo.Qa;
import com.xsd.service.AitestService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.StreamingChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.model.StreamingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */

@RestController
public class aiTestController {

    @Autowired
    private DeepSeekChatModel chatModel;

    @Autowired
    private AitestService aitestService;

    private final StreamingChatModel streamingModel;

    public aiTestController(StreamingChatModel streamingModel) {
        this.streamingModel = streamingModel;
    }

    /**
     *非流式对话
     * @param message
     * @return
     */
    @RequestMapping("/chat")
    public String chat(@RequestParam(value = "message", defaultValue = "你好") String message) {
        String call = chatModel.call(message);
        return call;
    }


    /**
     * 前端传递数据
     * {
     *     "mes": "你是谁"
     *     "uid":
     *     "cid":
     * }
     * @param qa
     * @param response
     * @return
     */
    @Transactional
    @PostMapping("/chatTest")
    public Flux<ServerSentEvent<String>> chatTest(@RequestBody Qa qa, HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        List<Message> messages = aitestService.findAll(qa);
        Prompt prompt = new Prompt(messages);

        // 用于保存完整响应的变量
        final StringBuilder fullResponseBuilder = new StringBuilder();

        return streamingModel.stream(prompt)
                .map(response01 -> response01.getResult().getOutput().getText())
                .doOnNext(chunk -> fullResponseBuilder.append(chunk))
                .map(chunk -> ServerSentEvent.builder(chunk).build())
                .doOnComplete(() -> {
                    String answer = fullResponseBuilder.toString();
                    qa.setRole(1);
                    aitestService.addById(qa);  //保存问题
                    qa.setRole(0);
                    qa.setMes(answer);
                    aitestService.addById(qa);  //保存回答
                });
    }


//流式接口备份
    @Transactional
    @PostMapping("/chatTest02")
    public Flux<String> chatTest02(@RequestBody Qa qa, HttpServletResponse response) {
        response.setCharacterEncoding("UTF-8");
        List<Message> messages = aitestService.findAll(qa);
        Prompt prompt = new Prompt(messages);

        // 用于保存完整响应的变量
        final StringBuilder fullResponseBuilder = new StringBuilder();
        return streamingModel.stream(prompt)
                .map(response01 ->response01.getResult().getOutput().getText())
                .doOnNext(chunk -> {
                    // 1. 将每个chunk添加到builder中
                    fullResponseBuilder.append(chunk);})
                .doOnComplete(() -> {
                    // 2. 流完成后，获取完整响应字符串
                    String answer = fullResponseBuilder.toString();
                    // 3. 将盖茨提问保存到数据库(question, answer)
                    qa.setRole(1);
                    aitestService.addById(qa);  //保存问题
                    qa.setRole(0);
                    qa.setMes(answer);
                    aitestService.addById(qa);  //保存回答
                });
    }


}
