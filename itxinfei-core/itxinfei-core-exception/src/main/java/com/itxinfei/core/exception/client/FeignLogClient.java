package com.itxinfei.core.exception.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.itxinfei.core.exception.enums.constants.LogConstant;
import com.itxinfei.core.exception.feign.LogTraceClient;
import com.itxinfei.core.exception.model.ErrorLogDTO;
import com.itxinfei.core.exception.model.OperateLogDTO;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.ExceptionUtil;
import com.itxinfei.core.util.utils.Fc;

/**
 * 日志处理器，去调用 itxinfei-log 的接口
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@RequiredArgsConstructor
public class FeignLogClient implements LogClient {

    private final LogTraceClient logTraceClient;

    /**
     * 保存操作日志
     *
     * @author itxinfei（心飞为你飞）
     * @param operateLog 操作日志
     */
    @Override
    public void saveOperateLog(OperateLogDTO operateLog) {
        try {
            R<Long> r = logTraceClient.saveOperateLog(LogConstant.getInstance().getItxinfeiLog(), operateLog);
            if (Fc.isNull(r) || !r.isStatus()){
                log.error("操作日志保存失败={}",r);
            }
        }catch (Exception e){
            log.error("操作日志保存失败={}", ExceptionUtil.getMessage(e));
        }
    }

    /**
     * 保存错误日志
     *
     * @author itxinfei（心飞为你飞）
     * @param errorLog 错误日志
     */
    @Override
    public void saveErrorLog(ErrorLogDTO errorLog) {
        if (!isSaveError(errorLog)){
            log.error("保存错误日志接口错误={}",errorLog);
            return;
        }

        try {
            R<Long> r = logTraceClient.saveErrorLog(LogConstant.getInstance().getItxinfeiLog(), errorLog);
            if (Fc.isNull(r) || !r.isStatus()){
                log.error("错误日志保存失败={}", r);
            }
        }catch (Exception e){
            log.error("错误日志保存失败={}", ExceptionUtil.getMessage(e));
        }
    }

    public boolean isSaveError(ErrorLogDTO errorLog){
        if (Fc.equalsValue(errorLog.getServerName(), LogConstant.getInstance().getItxinfeiLog()) &&
                Fc.equalsValue(errorLog.getUrl(),"/log/saveErrorLog")){
            return false;
        }
        return true;
    }
}
