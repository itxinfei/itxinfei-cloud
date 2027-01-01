package com.itxinfei.resource.api.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.itxinfei.common.constants.AppConstant;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.resource.api.dto.*;

/**
 * 短信客户端
 *
 * @author itxinfei（心飞为你飞）
 */
@FeignClient(value = AppConstant.ITXINFEI_RESOURCE, fallbackFactory = SmsClientFallback.class, path = "/feign/resource/sms")
public interface SmsClient {

    /**
     * 发送验证码
     *
     * @author itxinfei（心飞为你飞）
     * @param smsValidateDTO 参数
     **/
    @PostMapping(value = "/sendValidate",produces =  MediaType.APPLICATION_JSON_VALUE)
	R<Boolean> sendValidate(@RequestBody SmsValidateDTO smsValidateDTO);

    /**
     * 验证码验证
     *
     * @author itxinfei（心飞为你飞）
     * @param validateDTO 参数
     **/
    @PostMapping(value = "/validate",produces =  MediaType.APPLICATION_JSON_VALUE)
	R<Boolean> validate(@RequestBody ValidateDTO validateDTO);
}
