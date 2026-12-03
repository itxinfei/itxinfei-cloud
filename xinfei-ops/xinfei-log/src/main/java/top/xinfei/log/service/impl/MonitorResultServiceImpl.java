package top.xinfei.log.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.core.util.rsp.Pg;
import top.xinfei.log.dbs.dao.LogMonitorResultDao;
import top.xinfei.log.dbs.dao.mapper.LogMonitorResultMapper;
import top.xinfei.log.dbs.entity.LogMonitorResult;
import top.xinfei.log.service.MonitorResultService;

import java.util.Map;

/**
 * @author mr.g
 */
@Service
@RequiredArgsConstructor
public class MonitorResultServiceImpl extends BaseServiceImpl<LogMonitorResultMapper, LogMonitorResult> implements MonitorResultService {

    private final LogMonitorResultDao monitorResultDao;

    @Override
    public Pg<LogMonitorResult> pageList(Map<String, Object> map) {
        return monitorResultDao.pg(Wrappers.getQueryWrapper(map).orderBy(LogMonitorResult::getCreateTime).desc());
    }
}
