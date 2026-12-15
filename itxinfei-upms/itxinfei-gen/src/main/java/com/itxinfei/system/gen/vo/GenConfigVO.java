package com.itxinfei.system.gen.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 生成器配置出参
 *
 * @author itxinfei
 */
@Data
public class GenConfigVO {

    private List<GenModuleVO> modules = new ArrayList<>();

    private String defaultClientCode;

    private String defaultParentMenuCode;

    private List<String> excludedTablePrefixes = new ArrayList<>();

    private boolean dataScopeEnabled;
}
