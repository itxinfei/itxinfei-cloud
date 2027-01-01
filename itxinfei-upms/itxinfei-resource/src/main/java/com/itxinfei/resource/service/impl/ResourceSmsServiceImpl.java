package com.itxinfei.resource.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.resource.dbs.dao.ResourceSmsDao;
import com.itxinfei.resource.dbs.dao.mapper.ResourceSmsMapper;
import com.itxinfei.resource.dbs.entity.ResourceSms;
import com.itxinfei.resource.service.ResourceSmsService;

/**
 * 短信配置服务实现类
 * <p>
 * 短信配置表服务实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class ResourceSmsServiceImpl extends BaseServiceImpl<ResourceSmsMapper, ResourceSms> implements ResourceSmsService {

    private final ResourceSmsDao resourceSmsDao;

    /**
     * 通过code查询短信配置
     *
     * @author itxinfei（心飞为你飞）
     * @param code 短信编码
     * @return TbResourceSms 短信配置实体
     */
    @Override
    public ResourceSms getByCode(String code) {
        return resourceSmsDao.getByCode(code);
    }
}
