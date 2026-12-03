package top.xinfei.system.dbs.dao.client.mapper;

import org.apache.ibatis.annotations.Mapper;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.system.dbs.entity.client.CoreClient;

/**
 * 客户端数据访问映射器
 * 
 * @author mr.g
 */
@Mapper
public interface CoreClientMapper extends XinfeiBaseMapper<CoreClient> {
}
