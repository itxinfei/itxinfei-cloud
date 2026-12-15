package ${config.packageName}.dbs.entity;

import com.mybatisflex.annotation.Id;
import com.mybatisflex.annotation.KeyType;
import com.mybatisflex.annotation.Table;
import com.mybatisflex.core.keygen.KeyGenerators;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.itxinfei.common.validated.group.Validation;
<#if config.dictColumns?size gt 0>
import com.itxinfei.core.dbs.dictbind.annotation.Dict;
</#if>
<#if config.tenant>
import com.itxinfei.core.dbs.tenant.entity.TenantEntity;
<#else>
import com.itxinfei.core.dbs.dbs.entity.base.BaseEntity;
</#if>

/**
 * ${config.tableComment}
 * <p>
 * 表：${config.tableName}，由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}，重新生成前请先比对已有文件。
 *
 * @author ${config.author}
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Table("${config.tableName}")
public class ${config.className} extends <#if config.tenant>TenantEntity<#else>BaseEntity</#if> {

    @Id(keyType = KeyType.Generator, value = KeyGenerators.flexId)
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
<#if column.dict>
    @Dict(name = "${column.dictTypeCode}")
</#if>
    private ${column.javaType} ${column.javaField};
</#list>
}
