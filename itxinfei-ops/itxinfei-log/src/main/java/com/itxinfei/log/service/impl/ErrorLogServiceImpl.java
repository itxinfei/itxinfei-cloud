package com.itxinfei.log.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.log.dbs.dao.mapper.LogErrorMapper;
import com.itxinfei.log.dbs.entity.LogError;
import com.itxinfei.log.service.ErrorLogService;

/**
 * @author itxinfei（心飞为你飞）
 */
@Service
@AllArgsConstructor
public class ErrorLogServiceImpl extends BaseServiceImpl<LogErrorMapper, LogError> implements ErrorLogService {

}
