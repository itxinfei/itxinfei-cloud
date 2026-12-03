package top.xinfei.log.dbs.dao;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogMonitorParamMapper;
import top.xinfei.log.dbs.entity.LogMonitorParam;

/**
 * @author mr.g
 */
@Repository
public class LogMonitorParamDao extends XinfeiServiceImpl<LogMonitorParamMapper, LogMonitorParam> {
}
