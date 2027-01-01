package com.itxinfei.resource.service.sms;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import com.itxinfei.common.enums.SmsCategoryEnum;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.utils.BeanUtil;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.GuavaCache;
import com.itxinfei.resource.dbs.dao.ResourceSmsDao;
import com.itxinfei.resource.dbs.entity.ResourceSms;
import com.itxinfei.resource.service.sms.properties.AliSmsProperties;
import com.itxinfei.resource.service.sms.storage.AliSmsTemplate;

import java.util.concurrent.TimeUnit;

import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_FOUND_SMS_TEMPLATE;

/**
 * 短信构建器
 *
 * @author itxinfei（心飞为你飞）
 */
@Component
@AllArgsConstructor
public class SmsBuilder {

    private final GuavaCache<SmsTemplate> cache = GuavaCache.getInstance(5L, TimeUnit.MINUTES);
    private ResourceSmsDao resourceSmsDao;

    /**
     * 获取短信模板
     *
     * @param code 短信编码
     * @return SmsTemplate 短信模板
     * @author itxinfei（心飞为你飞）
     * @since 2024-03-06
     */
    public SmsTemplate getTemplate(String code){
        SmsTemplate smsTemplate = cache.get(code);
        if (Fc.notNull(smsTemplate)){
            return smsTemplate;
        }

        ResourceSms resourceSms = resourceSmsDao.getByCode(code);
        switch (SmsCategoryEnum.getEnum(resourceSms.getCategory())) {
            case ALI:
                smsTemplate = new AliSmsTemplate(BeanUtil.copyProperties(resourceSms, AliSmsProperties.class));
                cache.put(code, smsTemplate);
                return smsTemplate;
            default:
                ItxinfeiAssert.createException(ItxinfeiError.NotFind, NOT_FOUND_SMS_TEMPLATE);
                return null;
        }
    }

}
