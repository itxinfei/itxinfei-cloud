package com.itxinfei.system.gen.metadata;

import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.system.gen.model.GenColumn;
import com.itxinfei.system.gen.model.GenTable;
import com.itxinfei.system.gen.util.NameUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 只读元数据读取：直接查询 information_schema，不经过 MyBatis 拦截器。
 *
 * @author itxinfei
 */
@Component
@RequiredArgsConstructor
public class MetadataReader {

    private static final Set<String> AUDIT_COLUMNS = Set.of(
            "id", "create_user", "create_time", "update_user", "update_time", "delete_time", "create_org", "tenant_code");

    private static final List<String> ENABLE_COLUMN_NAMES = List.of("status", "is_stop", "is_enable");

    private static final String TABLE_NAME_PATTERN = "[A-Za-z0-9_]{1,64}";

    private final DataSource dataSource;

    /**
     * 查询表清单
     *
     * @param tableName    表名关键字
     * @param tableComment 注释关键字
     * @return 表清单
     **/
    public List<GenTable> listTables(String tableName, String tableComment) {
        StringBuilder sql = new StringBuilder("""
                SELECT TABLE_NAME, TABLE_COMMENT
                FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_TYPE = 'BASE TABLE'
                """);
        List<String> params = new ArrayList<>();
        if (tableName != null && !tableName.isBlank()) {
            sql.append(" AND TABLE_NAME LIKE CONCAT('%', ?, '%')");
            params.add(tableName.trim());
        }
        if (tableComment != null && !tableComment.isBlank()) {
            sql.append(" AND TABLE_COMMENT LIKE CONCAT('%', ?, '%')");
            params.add(tableComment.trim());
        }
        sql.append(" ORDER BY TABLE_NAME");

        List<GenTable> tables = new ArrayList<>();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                statement.setString(i + 1, params.get(i));
            }
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    GenTable table = new GenTable();
                    table.setTableName(resultSet.getString("TABLE_NAME"));
                    table.setTableComment(defaultComment(resultSet.getString("TABLE_COMMENT"), table.getTableName()));
                    table.setClassName(NameUtils.toClassName(table.getTableName()));
                    table.setEntityVar(NameUtils.toEntityVar(table.getClassName()));
                    table.setMenuName(table.getTableComment());
                    table.setMenuCode(NameUtils.toUpperSnake(table.getTableName()));
                    tables.add(table);
                }
            }
        } catch (SQLException e) {
            ItxinfeiAssert.createException(ItxinfeiError.Unknown, e.getMessage());
        }
        return tables;
    }

    /**
     * 读取单表元数据
     *
     * @param tableName 表名
     * @return 表元数据
     **/
    public GenTable readTable(String tableName) {
        ItxinfeiAssert.notEmpty(tableName, ItxinfeiError.Arg, "表名不可为空");
        ItxinfeiAssert.isTrue(tableName.matches(TABLE_NAME_PATTERN), ItxinfeiError.Arg,
                "表名[" + tableName + "]不合法，只允许字母、数字与下划线");

        GenTable table = new GenTable();
        table.setTableName(tableName);

        try (Connection connection = dataSource.getConnection()) {
            readTableInfo(connection, table);
            List<GenColumn> columns = readColumns(connection, tableName);
            ItxinfeiAssert.notEmpty(columns, ItxinfeiError.NotFind, "表[" + tableName + "]没有可读取的字段");
            markUniqueColumn(connection, tableName, columns);

            table.setColumns(columns);
            table.setTableComment(defaultComment(table.getTableComment(), tableName));
            table.setClassName(NameUtils.toClassName(tableName));
            table.setEntityVar(NameUtils.toEntityVar(table.getClassName()));
            table.setMenuName(table.getTableComment());
            table.setMenuCode(NameUtils.toUpperSnake(tableName));
            table.setTenant(columns.stream().anyMatch(GenColumn::isTenantColumn));
            table.setEnableColumn(resolveEnableColumn(columns));
            validatePrimaryKey(table);
        } catch (SQLException e) {
            ItxinfeiAssert.createException(ItxinfeiError.Unknown, e.getMessage());
        }
        return table;
    }

    /**
     * 菜单编码是否已存在
     **/
    public boolean functionExists(String code) {
        return countBySql("SELECT COUNT(1) FROM tb_core_function WHERE code = ? AND delete_time = 0", code) > 0;
    }

    /**
     * 父菜单是否已挂载到顶级菜单
     **/
    public boolean functionMounted(String code) {
        String sql = """
                SELECT COUNT(1)
                FROM tb_core_function_menu fm
                JOIN tb_core_function f ON f.id = fm.function_id
                WHERE f.code = ? AND f.delete_time = 0 AND fm.delete_time = 0
                """;
        return countBySql(sql, code) > 0;
    }

    private long countBySql(String sql, String code) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            ItxinfeiAssert.createException(ItxinfeiError.Unknown, e.getMessage());
            return 0L;
        }
    }

    private void readTableInfo(Connection connection, GenTable table) throws SQLException {
        String sql = """
                SELECT TABLE_COMMENT
                FROM information_schema.TABLES
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND TABLE_TYPE = 'BASE TABLE'
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, table.getTableName());
            try (ResultSet resultSet = statement.executeQuery()) {
                ItxinfeiAssert.isTrue(resultSet.next(), ItxinfeiError.NotFind, "表[" + table.getTableName() + "]不存在");
                table.setTableComment(resultSet.getString("TABLE_COMMENT"));
            }
        }
    }

    private List<GenColumn> readColumns(Connection connection, String tableName) throws SQLException {
        String sql = """
                SELECT COLUMN_NAME, COLUMN_TYPE, DATA_TYPE, IS_NULLABLE, COLUMN_KEY, EXTRA,
                       COLUMN_COMMENT, CHARACTER_MAXIMUM_LENGTH, NUMERIC_PRECISION
                FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
                ORDER BY ORDINAL_POSITION
                """;
        List<GenColumn> columns = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    columns.add(buildColumn(resultSet));
                }
            }
        }
        return columns;
    }

    private GenColumn buildColumn(ResultSet resultSet) throws SQLException {
        GenColumn column = new GenColumn();
        column.setColumnName(resultSet.getString("COLUMN_NAME"));
        column.setColumnType(resultSet.getString("COLUMN_TYPE"));
        column.setDataType(resultSet.getString("DATA_TYPE"));
        column.setNullable("YES".equalsIgnoreCase(resultSet.getString("IS_NULLABLE")));
        column.setPrimaryKey("PRI".equalsIgnoreCase(resultSet.getString("COLUMN_KEY")));
        String extra = resultSet.getString("EXTRA");
        column.setAutoIncrement(extra != null && extra.toLowerCase().contains("auto_increment"));
        long length = resultSet.getLong("CHARACTER_MAXIMUM_LENGTH");
        column.setLength(resultSet.wasNull() ? null : (int) length);
        column.setColumnComment(resultSet.getString("COLUMN_COMMENT"));
        column.setJavaField(NameUtils.toFieldName(column.getColumnName()));
        column.setLabel(column.getColumnComment() == null || column.getColumnComment().isBlank()
                ? column.getJavaField() : column.getColumnComment());
        column.setJavaType(JavaTypeMapper.javaType(column.getDataType(), column.getColumnType()));
        column.setTsType(JavaTypeMapper.tsType(column.getJavaType()));
        column.setFormComponent(JavaTypeMapper.formComponent(column.getDataType(), column.getJavaType()));
        column.setAuditColumn(AUDIT_COLUMNS.contains(column.getColumnName()));
        column.setTenantColumn("tenant_code".equals(column.getColumnName()));

        boolean text = "Textarea".equals(column.getFormComponent());
        boolean binary = "byte[]".equals(column.getJavaType());
        column.setListFlag(!binary && !text);
        column.setFormFlag(!binary);
        column.setQueryFlag(!binary && !text && (column.isStringType() || column.isBooleanType() || column.isDateType()));
        column.setQueryType(column.isStringType() && !text ? "LIKE" : "EQ");
        column.setRequired(!column.isNullable() && !column.isPrimaryKey() && !column.isAutoIncrement());
        return column;
    }

    private void markUniqueColumn(Connection connection, String tableName, List<GenColumn> columns) throws SQLException {
        String sql = """
                SELECT INDEX_NAME, COLUMN_NAME, NON_UNIQUE
                FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
                ORDER BY INDEX_NAME, SEQ_IN_INDEX
                """;
        Map<String, List<String>> indexColumns = new LinkedHashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, tableName);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    if (resultSet.getInt("NON_UNIQUE") == 0
                            && !"PRIMARY".equalsIgnoreCase(resultSet.getString("INDEX_NAME"))) {
                        indexColumns.computeIfAbsent(resultSet.getString("INDEX_NAME"), key -> new ArrayList<>())
                                .add(resultSet.getString("COLUMN_NAME"));
                    }
                }
            }
        }

        List<String> candidates = indexColumns.values().stream()
                .filter(value -> value.size() == 1)
                .map(value -> value.get(0))
                .toList();
        if (candidates.isEmpty()) {
            return;
        }
        String uniqueColumn = candidates.contains("code") ? "code" : candidates.get(0);
        columns.stream()
                .filter(column -> uniqueColumn.equals(column.getColumnName()))
                .findFirst()
                .ifPresent(column -> column.setUnique(true));
    }

    private String resolveEnableColumn(List<GenColumn> columns) {
        for (String name : ENABLE_COLUMN_NAMES) {
            boolean found = columns.stream().anyMatch(column -> name.equals(column.getColumnName())
                    && (column.isBooleanType() || "Integer".equals(column.getJavaType())));
            if (found) {
                return name;
            }
        }
        return null;
    }

    private void validatePrimaryKey(GenTable table) {
        List<GenColumn> primaryKeys = table.getColumns().stream().filter(GenColumn::isPrimaryKey).toList();
        ItxinfeiAssert.isTrue(primaryKeys.size() == 1, ItxinfeiError.Arg,
                "表[" + table.getTableName() + "]必须使用单列主键");
        GenColumn primaryKey = primaryKeys.get(0);
        ItxinfeiAssert.isTrue("id".equals(primaryKey.getColumnName()) && "Long".equals(primaryKey.getJavaType()),
                ItxinfeiError.Arg,
                "表[" + table.getTableName() + "]主键必须为 id bigint");
        table.setPkField(primaryKey.getJavaField());
        table.setPkJavaType(primaryKey.getJavaType());
    }

    private String defaultComment(String comment, String tableName) {
        return comment == null || comment.isBlank() ? tableName : comment;
    }
}
