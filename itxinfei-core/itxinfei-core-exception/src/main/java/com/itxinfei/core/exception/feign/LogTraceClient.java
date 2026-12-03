package com.itxinfei.core.exception.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import com.itxinfei.core.exception.enums.constants.LogConstant;
import com.itxinfei.core.exception.model.ErrorLogDTO;
import com.itxinfei.core.exception.model.OperateLogDTO;
import com.itxinfei.core.feign.config.DynamicFeignConfig;
import com.itxinfei.core.util.rsp.R;

import static com.itxinfei.core.feign.config.DynamicFeignConfig.SERVICE_PARAM_NAME;

@FeignClient(
        name = LogConstant.ITXINFEI_LOG,
        contextId = "logTraceClient",
        configuration = DynamicFeignConfig.class,
        path = "/log"
)
public interface LogTraceClient {

    @PostMapping("/saveOperateLog")
    R<Long> saveOperateLog(
            @RequestParam(SERVICE_PARAM_NAME) String serviceName,
            @RequestBody OperateLogDTO operateLog
    );

    @PostMapping("/saveErrorLog")
    R<Long> saveErrorLog(
            @RequestParam(SERVICE_PARAM_NAME) String serviceName,
            @RequestBody ErrorLogDTO errorLogDto
    );

}
