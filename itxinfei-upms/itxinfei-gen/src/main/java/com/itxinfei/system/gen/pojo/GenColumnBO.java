package com.itxinfei.system.gen.pojo;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 列生成配置（前端可覆盖项）
 *
 * @author itxinfei
 */
@Data
public class GenColumnBO {

    /**
     * 列名
     **/
    @NotBlank(message = "列名不可为空")
    private String columnName;

    /**
     * Java 字段名
     **/
    private String javaField;

    /**
     * 展示名称
     **/
    private String label;

    /**
     * 查询方式
     **/
    private String queryType;

    /**
     * 是否作为查询条件
     **/
    private Boolean queryFlag;

    /**
     * 是否出现在列表
     **/
    private Boolean listFlag;

    /**
     * 是否出现在表单
     **/
    private Boolean formFlag;

    /**
     * 表单组件
     **/
    private String formComponent;

    /**
     * 字典类型编码
     **/
    private String dictTypeCode;

    /**
     * 是否必填
     **/
    private Boolean required;
}
