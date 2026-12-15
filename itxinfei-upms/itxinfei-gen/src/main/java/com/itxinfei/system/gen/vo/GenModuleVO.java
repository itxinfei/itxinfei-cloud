package com.itxinfei.system.gen.vo;

import lombok.Data;

/**
 * 目标模块出参
 *
 * @author itxinfei
 */
@Data
public class GenModuleVO {

    private String name;

    private String packageName;

    private String apiPrefixEnv;

    private String apiBase;

    private String viewDir;
}
