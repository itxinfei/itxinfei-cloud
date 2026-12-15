package com.itxinfei.system.gen.template;

import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.system.gen.config.GenProperties;
import com.itxinfei.system.gen.model.GenConfig;
import com.itxinfei.system.gen.model.GenFile;
import com.itxinfei.system.gen.util.SqlBuilder;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * 模板渲染与 zip 打包
 *
 * @author itxinfei
 */
@Component
public class TemplateEngine {

    private final freemarker.template.Configuration configuration;

    private final GenProperties properties;

    public TemplateEngine(@Qualifier("genFreeMarkerConfiguration") freemarker.template.Configuration configuration,
                          GenProperties properties) {
        this.configuration = configuration;
        this.properties = properties;
    }

    /**
     * 渲染单个模板
     **/
    public String render(String templateName, Map<String, Object> model) {
        try {
            Template template = configuration.getTemplate(templateName, "UTF-8");
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            return writer.toString();
        } catch (IOException | TemplateException e) {
            ItxinfeiAssert.createException(ItxinfeiError.Unknown, "模板[" + templateName + "]渲染失败:" + e.getMessage());
            return "";
        }
    }

    /**
     * 渲染全部生成文件
     **/
    public List<GenFile> renderAll(GenConfig config) {
        Map<String, Object> model = buildModel(config);
        List<GenFile> files = new ArrayList<>();
        for (TemplateSpec spec : specs(config)) {
            files.add(new GenFile(spec.path(), spec.language(), render(spec.template(), model)));
        }
        ItxinfeiAssert.isTrue(files.size() <= properties.getMaxPreviewFiles(), ItxinfeiError.Arg,
                "生成文件数量超过上限" + properties.getMaxPreviewFiles());
        return files;
    }

    /**
     * 打包 zip
     **/
    public byte[] zip(List<GenFile> files) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(output, StandardCharsets.UTF_8)) {
            for (GenFile file : files) {
                ItxinfeiAssert.isTrue(isSafePath(file.getPath()), ItxinfeiError.Arg,
                        "非法文件路径:" + file.getPath());
                ZipEntry entry = new ZipEntry(file.getPath());
                zip.putNextEntry(entry);
                zip.write(file.getContent().getBytes(StandardCharsets.UTF_8));
                zip.closeEntry();
            }
        } catch (IOException e) {
            ItxinfeiAssert.createException(ItxinfeiError.Unknown, "zip 打包失败:" + e.getMessage());
        }
        return output.toByteArray();
    }

    private Map<String, Object> buildModel(GenConfig config) {
        Map<String, Object> model = new HashMap<>();
        model.put("config", config);
        model.put("table", config.getTable());
        model.put("functions", SqlBuilder.buildFunctions(config));
        model.put("menuNameSql", SqlBuilder.quote(config.getMenuName()));
        model.put("dataScopeCode", SqlBuilder.dataScopeCode(config));
        model.put("dataScopeClass", SqlBuilder.dataScopeClass(config));
        return model;
    }

    private List<TemplateSpec> specs(GenConfig config) {
        String javaRoot = config.getModuleRoot() + "/src/main/java/"
                + config.getPackageName().replace('.', '/') + "/";
        String apiRoot = "itxinfei-ui/apps/web-admin/src/api/" + config.getModule().getName() + "/";
        String viewRoot = "itxinfei-ui/apps/web-admin/src/views/" + config.getViewDir() + "/" + config.getEntityVar() + "/";
        String localeRoot = "itxinfei-ui/apps/web-admin/src/locales/langs/";
        String className = config.getClassName();
        String entityVar = config.getEntityVar();
        String snake = config.getSnakeName();

        return List.of(
                new TemplateSpec("entity.java.ftl",
                        javaRoot + "dbs/entity/" + className + ".java", "java"),
                new TemplateSpec("mapper.java.ftl",
                        javaRoot + "dbs/dao/mapper/" + className + "Mapper.java", "java"),
                new TemplateSpec("dao.java.ftl",
                        javaRoot + "dbs/dao/" + className + "Dao.java", "java"),
                new TemplateSpec("service.java.ftl",
                        javaRoot + "service/" + className + "Service.java", "java"),
                new TemplateSpec("serviceImpl.java.ftl",
                        javaRoot + "service/impl/" + className + "ServiceImpl.java", "java"),
                new TemplateSpec("bo.java.ftl",
                        javaRoot + "pojo/" + className + config.getInputSuffix() + ".java", "java"),
                new TemplateSpec("vo.java.ftl",
                        javaRoot + "pojo/" + className + "VO.java", "java"),
                new TemplateSpec("controller.java.ftl",
                        javaRoot + "controller/" + className + "Controller.java", "java"),
                new TemplateSpec("api.ts.ftl",
                        apiRoot + entityVar + ".ts", "typescript"),
                new TemplateSpec("index.vue.ftl",
                        viewRoot + "index.vue", "vue"),
                new TemplateSpec("data.ts.ftl",
                        viewRoot + "data.ts", "typescript"),
                new TemplateSpec("form.vue.ftl",
                        viewRoot + "modules/form.vue", "vue"),
                new TemplateSpec("locale.zh.json.ftl",
                        localeRoot + "zh-CN/gen_" + snake + ".json", "json"),
                new TemplateSpec("locale.en.json.ftl",
                        localeRoot + "en-US/gen_" + snake + ".json", "json"),
                new TemplateSpec("menu.sql.ftl",
                        "sql/" + config.getTableName() + "_menu.sql", "sql"),
                new TemplateSpec("README.txt.ftl", "README.txt", "text")
        );
    }

    private boolean isSafePath(String path) {
        return path != null && !path.isBlank()
                && !path.startsWith("/") && !path.contains("\\")
                && !path.contains("..") && !path.matches("^[A-Za-z]:.*");
    }

    /**
     * 模板与输出路径
     **/
    private record TemplateSpec(String template, String path, String language) {
    }
}
