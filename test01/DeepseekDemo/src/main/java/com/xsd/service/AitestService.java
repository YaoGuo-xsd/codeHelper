package com.xsd.service;

import com.xsd.pojo.Qa;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
public interface AitestService {
    /**
     * 查询全部对话信息
     */
    List<Message> findAll(Qa qa);

    /**
     * 根据id将单次提问插入数据库
     */
    void addById(Qa qa);
}
