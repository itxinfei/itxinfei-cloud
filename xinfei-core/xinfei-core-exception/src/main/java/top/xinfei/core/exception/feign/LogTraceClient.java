package top.xinfei.core.exception.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import top.xinfei.core.exception.enums.constants.LogConstant;
import top.xinfei.core.exception.model.ErrorLogDTO;
import top.xinfei.core.exception.model.OperateLogDTO;
import top.xinfei.core.feign.config.DynamicFeignConfig;
import top.xinfei.core.util.rsp.R;

import static top.xinfei.core.feign.config.DynamicFeignConfig.SERVICE_PARAM_NAME;

@FeignClient(
        name = LogConstant.XINFEI_LOG,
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
