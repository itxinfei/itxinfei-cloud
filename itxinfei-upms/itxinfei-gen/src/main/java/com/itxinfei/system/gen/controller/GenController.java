package com.itxinfei.system.gen.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.itxinfei.core.auth.annotation.Function;
import com.itxinfei.core.auth.annotation.Menu;
import com.itxinfei.core.boot.controller.BaseController;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.system.gen.pojo.GenConfigBO;
import com.itxinfei.system.gen.service.GenService;
import com.itxinfei.system.gen.vo.GenConfigVO;
import com.itxinfei.system.gen.vo.GenPreviewVO;
import com.itxinfei.system.gen.vo.GenTableVO;

import java.util.List;

/**
 * 代码生成器
 *
 * @author itxinfei
 */
@Tag(name = "代码生成")
@Validated
@RestController
@RequestMapping("/core/gen")
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "itxinfei.gen", name = "enabled", havingValue = "true", matchIfMissing = true)
public class GenController extends BaseController {

    private final GenService genService;

    @Function(value = "代码生成配置", menus = {
            @Menu(client = "admin", menuCode = "SYSTEM_GEN", code = "SYSTEM_GEN_CONFIG", type = Menu.TYPE.INTERFACE)
    })
    @Operation(summary = "生成器配置")
    @GetMapping(value = "/config", produces = MediaType.APPLICATION_JSON_VALUE)
    public R<GenConfigVO> config() {
        return R.data(genService.getConfig());
    }

    @Function(value = "代码生成表清单", menus = {
            @Menu(client = "admin", menuCode = "SYSTEM_GEN", code = "SYSTEM_GEN_TABLE", type = Menu.TYPE.INTERFACE)
    })
    @Operation(summary = "表清单")
    @GetMapping(value = "/table/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public R<List<GenTableVO>> list(@Parameter(description = "表名关键字") @RequestParam(required = false) String tableName,
                                    @Parameter(description = "表注释关键字") @RequestParam(required = false) String tableComment,
                                    @Parameter(description = "是否包含内部表") @RequestParam(required = false, defaultValue = "false") Boolean includeInternal) {
        return R.data(genService.listTables(tableName, tableComment, includeInternal));
    }

    @Function(value = "代码生成表详情", menus = {
            @Menu(client = "admin", menuCode = "SYSTEM_GEN", code = "SYSTEM_GEN_TABLE_DETAIL", type = Menu.TYPE.INTERFACE)
    })
    @Operation(summary = "表元数据")
    @GetMapping(value = "/table/{tableName}", produces = MediaType.APPLICATION_JSON_VALUE)
    public R<GenTableVO> get(@Parameter(description = "表名", required = true)
                             @NotBlank(message = "表名不可为空") @PathVariable("tableName") String tableName) {
        return R.data(genService.getTable(tableName));
    }

    @Function(value = "代码生成预览", menus = {
            @Menu(client = "admin", menuCode = "SYSTEM_GEN", code = "SYSTEM_GEN_PREVIEW", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "在线预览")
    @PostMapping(value = "/preview", produces = MediaType.APPLICATION_JSON_VALUE)
    public R<GenPreviewVO> preview(@Validated @RequestBody GenConfigBO config) {
        return R.data(genService.preview(config));
    }

    @Function(value = "代码生成下载", menus = {
            @Menu(client = "admin", menuCode = "SYSTEM_GEN", code = "SYSTEM_GEN_DOWNLOAD", type = Menu.TYPE.BTN)
    })
    @Operation(summary = "下载 zip")
    @PostMapping(value = "/download")
    public ResponseEntity<byte[]> download(@Validated @RequestBody GenConfigBO config) {
        byte[] zip = genService.download(config);
        String fileName = config.getTableName().replaceAll("[^A-Za-z0-9_]", "_") + ".zip";
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/zip"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(zip);
    }
}
