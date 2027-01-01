package com.itxinfei.core.dbs.service.impl;

import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.dbs.dao.mapper.base.ItxinfeiBaseMapper;
import com.itxinfei.core.dbs.dbs.entity.base.BaseEntity;
import com.itxinfei.core.dbs.service.BaseService;

/**
 * @author itxinfei（心飞为你飞）
 */
public class BaseServiceImpl<M extends ItxinfeiBaseMapper<T>,T extends BaseEntity> extends ItxinfeiServiceImpl<M,T> implements BaseService<T> {

}
