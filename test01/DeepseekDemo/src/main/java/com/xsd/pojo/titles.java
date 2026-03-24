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
public class titles {
    private Integer id;
    private String title;
    private Integer uid;
    private LocalDateTime createTime;
}
