package com.itxinfei.system.gen.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 代码生成器配置
 *
 * @author itxinfei
 */
@Data
@ConfigurationProperties(prefix = "itxinfei.gen")
public class GenProperties {

    /**
     * 是否启用代码生成器接口
     **/
    private boolean enabled = true;

    /**
     * 生成文件作者
     **/
    private String author = "itxinfei";

    /**
     * 入参对象后缀（BO/DTO）
     **/
    private String inputSuffix = "BO";

    /**
     * 默认客户端编码
     **/
    private String defaultClientCode = "admin";

    /**
     * 默认父菜单编码
     **/
    private String defaultParentMenuCode = "SYSTEM";

    /**
     * 预览文件数量上限
     **/
    private int maxPreviewFiles = 40;

    /**
     * 内部表前缀，默认从表清单中排除
     **/
    private List<String> excludedTablePrefixes = new ArrayList<>(List.of("tb_core_", "tb_log_", "tb_resource_", "tb_ai_"));

    /**
     * 需要排除的表
     **/
    private List<String> excludedTables = new ArrayList<>(List.of("undo_log"));

    /**
     * 允许生成的目标模块
     **/
    private List<Module> allowedModules = new ArrayList<>(List.of(
            module("system", "com.itxinfei.system", "VITE_SYSTEM_PREFIX_URL", "/core", "system"),
            module("user", "com.itxinfei.user", "VITE_USER_PREFIX_URL", "/core", "system"),
            module("resource", "com.itxinfei.resource", "VITE_RESOURCE_PREFIX_URL", "/resource", "resource")
    ));

    private static Module module(String name, String packageName, String apiPrefixEnv, String apiBase, String viewDir) {
        Module module = new Module();
        module.setName(name);
        module.setPackageName(packageName);
        module.setApiPrefixEnv(apiPrefixEnv);
        module.setApiBase(apiBase);
        module.setViewDir(viewDir);
        return module;
    }

    /**
     * 目标模块
     **/
    @Data
    public static class Module {

        /**
         * 模块名，同时用于 itxinfei-upms/itxinfei-{name} 目录
         **/
        private String name;

        /**
         * 基础包名
         **/
        private String packageName;

        /**
         * 前端 API 前缀环境变量名
         **/
        private String apiPrefixEnv;

        /**
         * 接口基础路径
         **/
        private String apiBase;

        /**
         * 前端视图目录
         **/
        private String viewDir;
    }
}
