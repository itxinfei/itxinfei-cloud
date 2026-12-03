package top.xinfei.resource.service.sms;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;
import top.xinfei.common.enums.SmsCategoryEnum;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.util.utils.BeanUtil;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.GuavaCache;
import top.xinfei.resource.dbs.dao.ResourceSmsDao;
import top.xinfei.resource.dbs.entity.ResourceSms;
import top.xinfei.resource.service.sms.properties.AliSmsProperties;
import top.xinfei.resource.service.sms.storage.AliSmsTemplate;

import java.util.concurrent.TimeUnit;

import static top.xinfei.common.constants.ServiceCodeConstants.NOT_FOUND_SMS_TEMPLATE;

/**
 * 短信构建器
 *
 * @author mr.g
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
     * @author mr.g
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
                XinfeiAssert.createException(XinfeiError.NotFind, NOT_FOUND_SMS_TEMPLATE);
                return null;
        }
    }

}
