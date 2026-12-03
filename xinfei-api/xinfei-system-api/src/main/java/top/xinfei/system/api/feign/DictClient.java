package top.xinfei.system.api.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import top.xinfei.common.constants.AppConstant;
import top.xinfei.core.util.rsp.R;
import top.xinfei.system.api.dto.SelectDTO;

import java.util.List;

/**
 * system服务字典Feign客户端
 *
 * @author mr.g
 */
@FeignClient(value = AppConstant.XINFEI_SYSTEM, fallbackFactory = DictClientFallback.class, path = "feign/core/dict")
public interface DictClient {

    /**
     * 根据dictTypeCode查询字典
     *
     * @author mr.g
     */
    @GetMapping("/queryDictByType")
    R<List<SelectDTO>> queryDictByType(@RequestParam("dictTypeCode") String dictTypeCode);
}
