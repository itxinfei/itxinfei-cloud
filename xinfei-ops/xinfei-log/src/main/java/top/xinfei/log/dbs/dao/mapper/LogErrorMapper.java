package top.xinfei.log.dbs.dao.mapper;

import org.apache.ibatis.annotations.Mapper;
import top.xinfei.core.dbs.config.annotation.NoSqlLog;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.log.dbs.entity.LogError;

/**
 * 错误日志
 *
 * @author mr.g
 */
@Mapper
public interface LogErrorMapper extends XinfeiBaseMapper<LogError> {

	/**
	 * 插入一条记录
	 *
	 * @param entity 实体对象
	 * @return 插入数量
	 */
	@NoSqlLog
	int insert(LogError entity);
}
