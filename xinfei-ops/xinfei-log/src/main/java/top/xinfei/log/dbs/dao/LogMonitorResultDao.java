package top.xinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogMonitorResultMapper;
import top.xinfei.log.dbs.entity.LogMonitorResult;

/**
 * @author mr.g
 */
@Repository
public class LogMonitorResultDao extends XinfeiServiceImpl<LogMonitorResultMapper, LogMonitorResult> {
}
