package ${config.packageName}.dbs.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.itxinfei.core.dbs.dbs.dao.mapper.base.ItxinfeiBaseMapper;
import ${config.packageName}.dbs.entity.${config.className};

/**
 * ${config.tableComment} Mapper
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
@Mapper
public interface ${config.className}Mapper extends ItxinfeiBaseMapper<${config.className}> {
}
