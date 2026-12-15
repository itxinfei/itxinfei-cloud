package com.itxinfei.system.gen.model;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 生成告警
 *
 * @author itxinfei
 */
@Data
@AllArgsConstructor
public class GenWarning {

    /**
     * 告警编码
     **/
    private String code;

    /**
     * 告警内容
     **/
    private String message;
}
