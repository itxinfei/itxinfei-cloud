package top.xinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogMonitorSettingMapper;
import top.xinfei.log.dbs.entity.LogMonitorSetting;

/**
 * @author mr.g
 */
@Repository
public class LogMonitorSettingDao extends XinfeiServiceImpl<LogMonitorSettingMapper, LogMonitorSetting> {
}
