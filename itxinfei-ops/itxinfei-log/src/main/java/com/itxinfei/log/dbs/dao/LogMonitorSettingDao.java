package com.itxinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.log.dbs.dao.mapper.LogMonitorSettingMapper;
import com.itxinfei.log.dbs.entity.LogMonitorSetting;

/**
 * @author itxinfei（心飞为你飞）
 */
@Repository
public class LogMonitorSettingDao extends ItxinfeiServiceImpl<LogMonitorSettingMapper, LogMonitorSetting> {
}
