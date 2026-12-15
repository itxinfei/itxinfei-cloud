package ${config.packageName}.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import ${config.packageName}.dbs.entity.${config.className};

/**
 * ${config.tableComment} 出参
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ${config.className}VO extends ${config.className} {
}
