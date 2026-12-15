package ${config.packageName}.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.itxinfei.common.validated.group.Validation;

/**
 * ${config.tableComment} 入参
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
@Data
public class ${config.className}${config.inputSuffix} {

    @Schema(description = "主键")
    @NotNull(groups = Validation.Update.class, message = "ID不可为空")
    private ${config.pkJavaType} ${config.pkField};
<#list config.bizColumns as column>

<#if column.required>
<#if column.stringType>
    @NotBlank(groups = {Validation.Create.class, Validation.Update.class}, message = "${column.label?j_string}不可为空")
<#else>
    @NotNull(groups = {Validation.Create.class, Validation.Update.class}, message = "${column.label?j_string}不可为空")
</#if>
</#if>
    @Schema(description = "${column.label?j_string}<#if column.dict> 字典：${column.dictTypeCode}</#if>")
    private ${column.javaType} ${column.javaField};
</#list>
}
