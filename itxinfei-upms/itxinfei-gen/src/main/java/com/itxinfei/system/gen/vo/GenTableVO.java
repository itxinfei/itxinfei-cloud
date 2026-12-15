package com.itxinfei.system.gen.vo;

import com.itxinfei.system.gen.model.GenTable;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 表元数据出参
 *
 * @author itxinfei
 */
@Data
public class GenTableVO {

    private String tableName;

    private String tableComment;

    private String className;

    private String entityVar;

    private String moduleName;

    private String menuName;

    private String menuCode;

    private boolean tenant;

    private String enableColumn;

    private String uniqueColumn;

    private String pkField;

    private String pkJavaType;

    private List<GenColumnVO> columns = new ArrayList<>();

    private List<GenWarningVO> warnings = new ArrayList<>();

    /**
     * 转换
     **/
    public static GenTableVO of(GenTable table) {
        GenTableVO vo = new GenTableVO();
        vo.setTableName(table.getTableName());
        vo.setTableComment(table.getTableComment());
        vo.setClassName(table.getClassName());
        vo.setEntityVar(table.getEntityVar());
        vo.setModuleName(table.getModuleName());
        vo.setMenuName(table.getMenuName());
        vo.setMenuCode(table.getMenuCode());
        vo.setTenant(table.isTenant());
        vo.setEnableColumn(table.getEnableColumn());
        vo.setUniqueColumn(table.getUniqueColumn());
        vo.setPkField(table.getPkField());
        vo.setPkJavaType(table.getPkJavaType());
        vo.setColumns(table.getColumns().stream().map(GenColumnVO::of).toList());
        return vo;
    }
}
