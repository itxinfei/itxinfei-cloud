package com.itxinfei.core.exception.client;

import com.itxinfei.core.exception.model.ErrorLogDTO;
import com.itxinfei.core.exception.model.OperateLogDTO;

/**
 * Feign接口类
 *
 * @author itxinfei（心飞为你飞）
 */
public interface LogClient {

	/**
	 * 保存操作日志
	 * @param operateLog
	 * @return
	 */
	void saveOperateLog(OperateLogDTO operateLog);

	/**
	 * 保存错误日志
	 * @author itxinfei（心飞为你飞）
	 * @param errorLog
	 * @return com.itxinfei.itxinfei.module.base.vo.ResponseData<java.lang.Boolean>
	 */
	void saveErrorLog(ErrorLogDTO errorLog);

}
