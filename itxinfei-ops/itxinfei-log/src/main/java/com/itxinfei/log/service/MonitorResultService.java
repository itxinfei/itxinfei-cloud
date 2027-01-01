package com.itxinfei.log.service;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.log.dbs.entity.LogMonitorResult;

import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
 */
public interface MonitorResultService extends BaseService<LogMonitorResult> {

    /**
     * 查询监控结果列表
     * @author itxinfei（心飞为你飞）
     * @param map 查询参数
     * @return 分页列表
     */
	Pg<LogMonitorResult> pageList(Map<String,Object> map);
}
