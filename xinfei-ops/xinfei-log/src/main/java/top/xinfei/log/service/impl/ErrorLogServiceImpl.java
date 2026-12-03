package top.xinfei.log.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.log.dbs.dao.mapper.LogErrorMapper;
import top.xinfei.log.dbs.entity.LogError;
import top.xinfei.log.service.ErrorLogService;

/**
 * @author mr.g
 */
@Service
@AllArgsConstructor
public class ErrorLogServiceImpl extends BaseServiceImpl<LogErrorMapper, LogError> implements ErrorLogService {

}
