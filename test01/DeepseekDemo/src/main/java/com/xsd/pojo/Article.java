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
@AllArgsConstructor
@NoArgsConstructor
public class Article {
    private Integer id;
    private String title;
    private String contentMd;  // 原始md文档
    private String contentHtml;  // 渲染之后的md文档
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer uid;
}
