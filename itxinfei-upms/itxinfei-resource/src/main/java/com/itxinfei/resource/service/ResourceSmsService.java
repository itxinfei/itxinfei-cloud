package com.itxinfei.resource.service;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.resource.dbs.entity.ResourceSms;

/**
 * 短信配置服务接口
 * <p>
 * 短信配置表服务类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface ResourceSmsService extends BaseService<ResourceSms> {

    /**
     * 通过code查询短信配置
     *
     * @author itxinfei（心飞为你飞）
     * @param code 短信编码
     * @return TbResourceSms 短信配置实体
     */
    ResourceSms getByCode(String code);

}
