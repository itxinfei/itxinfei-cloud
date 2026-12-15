package ${config.packageName}.controller;

import com.github.xiaoymin.knife4j.annotations.Ignore;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.itxinfei.common.validated.group.Validation;
import com.itxinfei.core.auth.annotation.Function;
import com.itxinfei.core.auth.annotation.Menu;
import com.itxinfei.core.boot.argument.RequestSingleBody;
import com.itxinfei.core.boot.controller.BaseController;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.Fc;
import ${config.packageName}.pojo.${config.className}${config.inputSuffix};
import ${config.packageName}.pojo.${config.className}VO;
import ${config.packageName}.service.${config.className}Service;

import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

/**
 * ${config.tableComment} Controller
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}，Controller 只做参数接收与结果包装。
 *
 * @author ${config.author}
 */
@Tag(name = "${config.menuName?j_string}")
@RestController
@RequestMapping("${config.apiPath}")
@RequiredArgsConstructor
@Validated
public class ${config.className}Controller extends BaseController {

    private final ${config.className}Service ${config.entityVar}Service;

    @Function(value = "${config.menuName?j_string}列表", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_LIST", type = Menu.TYPE.INTERFACE)
    })
    @Operation(summary = "分页")
    @Parameters({
            @Parameter(name = "pageNum", description = "第几页", example = "1", schema = @Schema(defaultValue = "1", type = "integer"), in = ParameterIn.QUERY, required = true),
            @Parameter(name = "pageSize", description = "每页长度", example = "10", schema = @Schema(defaultValue = "10", type = "integer"), in = ParameterIn.QUERY, required = true)<#list config.queryColumns as column>,
            @Parameter(name = "${column.queryField}", description = "${column.label?j_string}", in = ParameterIn.QUERY)</#list>
    })
    @GetMapping(value = "/list", produces = APPLICATION_JSON_VALUE)
    public R<Pg<${config.className}VO>> list(@Ignore @RequestParam(required = false) Map<String, Object> map) {
        return R.data(${config.entityVar}Service.pageVo(map));
    }

    @Function(value = "${config.menuName?j_string}详情", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_DETAIL", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "详情")
    @GetMapping(value = "/get/{id}", produces = APPLICATION_JSON_VALUE)
    public R<${config.className}VO> get(@Parameter(description = "主键")
                                        @NotNull(message = "主键不可为空") @PathVariable("id") ${config.pkJavaType} id) {
        return R.data(${config.entityVar}Service.getDetail(id));
    }

    @Function(value = "${config.menuName?j_string}新增", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_ADD", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "新增")
    @PostMapping(value = "/add", produces = APPLICATION_JSON_VALUE)
    public R<${config.pkJavaType}> add(@Validated(Validation.Create.class) @RequestBody ${config.className}${config.inputSuffix} bo) {
        return R.data(${config.entityVar}Service.create${config.className}(bo));
    }

    @Function(value = "${config.menuName?j_string}修改", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_UPDATE", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "修改")
    @PutMapping(value = "/update", produces = APPLICATION_JSON_VALUE)
    public R<${config.pkJavaType}> update(@Validated(Validation.Update.class) @RequestBody ${config.className}${config.inputSuffix} bo) {
        return R.data(${config.entityVar}Service.update${config.className}(bo));
    }

    @Function(value = "${config.menuName?j_string}删除", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_DELETE", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "删除")
    @DeleteMapping(value = "/delete", produces = APPLICATION_JSON_VALUE)
    public R<Boolean> delete(@Parameter(description = "主键，多个逗号分割")
                             @NotBlank(message = "主键不可为空") @RequestParam String ids) {
        return R.status(${config.entityVar}Service.deleteInIds(Fc.toLongList(ids)));
    }
<#if config.enableSwitch>

    @Function(value = "${config.menuName?j_string}启用停用", menus = {
            @Menu(client = "${config.clientCode}", menuCode = "${config.menuCode}", code = "${config.menuCode}_ENABLE", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "启用停用")
    @PostMapping(value = "/enable/{id}", produces = APPLICATION_JSON_VALUE)
    public R<Boolean> enable(@Parameter(description = "主键")
                             @NotNull(message = "主键不可为空") @PathVariable("id") ${config.pkJavaType} id,
                             @Parameter(description = "状态")
                             @NotNull(message = "状态不可为空") @RequestSingleBody("status") Boolean status) {
        return R.status(${config.entityVar}Service.enable(id, status));
    }
</#if>
}
