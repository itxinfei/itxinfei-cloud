package com.itxinfei.system.gen.vo;

import com.itxinfei.system.gen.model.GenWarning;
import lombok.Data;

/**
 * 生成告警出参
 *
 * @author itxinfei
 */
@Data
public class GenWarningVO {

    private String code;

    private String message;

    /**
     * 转换
     **/
    public static GenWarningVO of(GenWarning warning) {
        GenWarningVO vo = new GenWarningVO();
        vo.setCode(warning.getCode());
        vo.setMessage(warning.getMessage());
        return vo;
    }
}
