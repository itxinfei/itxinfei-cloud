package com.itxinfei.log.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.log.dbs.dao.LogMonitorResultDao;
import com.itxinfei.log.dbs.dao.mapper.LogMonitorResultMapper;
import com.itxinfei.log.dbs.entity.LogMonitorResult;
import com.itxinfei.log.service.MonitorResultService;

import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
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
