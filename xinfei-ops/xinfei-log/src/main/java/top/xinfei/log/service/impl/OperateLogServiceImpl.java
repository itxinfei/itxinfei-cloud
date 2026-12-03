package top.xinfei.log.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogOperateMapper;
import top.xinfei.log.dbs.entity.LogOperate;
import top.xinfei.log.service.OperateLogService;

/**
 * @Author mr.g
 * @Date 2021/4/19 0019 19:15
 */
@Service
@AllArgsConstructor
public class OperateLogServiceImpl extends BaseServiceImpl<LogOperateMapper, LogOperate> implements OperateLogService {

}
