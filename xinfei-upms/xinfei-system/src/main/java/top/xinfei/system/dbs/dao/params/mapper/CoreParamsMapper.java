package top.xinfei.system.dbs.dao.params.mapper;


import org.apache.ibatis.annotations.Mapper;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.system.dbs.entity.params.CoreParam;


/**
 * 参数数据访问映射器
 * 
 * @author mr.g
 */
@Mapper
public interface CoreParamsMapper extends XinfeiBaseMapper<CoreParam> {}
