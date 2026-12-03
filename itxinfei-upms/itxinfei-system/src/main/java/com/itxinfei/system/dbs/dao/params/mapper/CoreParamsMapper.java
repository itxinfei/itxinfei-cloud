package com.itxinfei.system.dbs.dao.params.mapper;


import org.apache.ibatis.annotations.Mapper;
import com.itxinfei.core.dbs.dbs.dao.mapper.base.ItxinfeiBaseMapper;
import com.itxinfei.system.dbs.entity.params.CoreParam;


/**
 * 参数数据访问映射器
 * 
 * @author mr.g
 */
@Mapper
public interface CoreParamsMapper extends ItxinfeiBaseMapper<CoreParam> {}
