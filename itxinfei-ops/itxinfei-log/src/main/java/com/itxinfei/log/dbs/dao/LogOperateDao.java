package com.itxinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.log.dbs.dao.mapper.LogOperateMapper;
import com.itxinfei.log.dbs.entity.LogOperate;

/**
 * @author itxinfei（心飞为你飞）
 */
@Repository
public class LogOperateDao extends ItxinfeiServiceImpl<LogOperateMapper, LogOperate> {
}
