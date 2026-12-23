package com.itxinfei.core.exception.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import com.itxinfei.core.deploy.property.ItxinfeiProperties;
import com.itxinfei.core.exception.client.LogClient;
import com.itxinfei.core.exception.model.OperateLogDTO;
import com.itxinfei.core.exception.utils.FieldCompletionUtil;
import com.itxinfei.core.util.utils.Fc;

/**
 * 异步监听操作日志
 *
 * @Author 心飞为你飞
 * @Date 2021/5/1 0001 1:01
 */
@Slf4j
@RequiredArgsConstructor
public class OperateLogListener {

    private final ItxinfeiProperties properties;
    private final LogClient logClient;

    @Async
    @EventListener(OperateLogEvent.class)
    public void saveApiLog(OperateLogEvent event) {
        OperateLogDTO operateLog = (OperateLogDTO) event.getSource();
        FieldCompletionUtil.serverInfo(operateLog,properties);
        if (Fc.notNull(logClient)){
            logClient.saveOperateLog(operateLog);
        } else {
            log.warn("未发现LogClient实现类，无法处理操作日志，请继承LogClient进行实现...");
        }
    }

}
