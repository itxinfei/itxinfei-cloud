package com.itxinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.log.dbs.dao.mapper.LogErrorMapper;
import com.itxinfei.log.dbs.entity.LogError;

/**
 * @author itxinfei（心飞为你飞）
 */
@Repository
public class LogErrorDao extends ItxinfeiServiceImpl<LogErrorMapper, LogError> {
}
