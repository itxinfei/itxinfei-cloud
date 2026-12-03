package top.xinfei.core.dbs.service.impl;

import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.core.dbs.dbs.entity.base.BaseEntity;
import top.xinfei.core.dbs.service.BaseService;

/**
 * @author mr.g
 */
public class BaseServiceImpl<M extends XinfeiBaseMapper<T>,T extends BaseEntity> extends XinfeiServiceImpl<M,T> implements BaseService<T> {

}
