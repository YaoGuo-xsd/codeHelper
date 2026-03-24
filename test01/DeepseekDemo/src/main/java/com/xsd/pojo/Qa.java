package com.xsd.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @Author xsd
 * @Version 1.0 （版本号）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Qa {
    private Integer id;
    private String mes;   //问题or回答 文本
    private Integer role;  //文本角色 （1-用户 0-AI）
    private Integer uid;  //对应用户id
    private Integer cid;  //对话id
    private LocalDateTime createTime;
}
