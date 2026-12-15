package com.itxinfei.system.gen.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 生成文件
 *
 * @author itxinfei
 */
@Data
@AllArgsConstructor
public class GenFile {

    /**
     * 相对路径（统一使用 /）
     **/
    private String path;

    /**
     * 语言标识
     **/
    private String language;

    /**
     * 文件内容
     **/
    private String content;
}
