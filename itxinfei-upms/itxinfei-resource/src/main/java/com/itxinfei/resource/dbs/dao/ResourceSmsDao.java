package com.itxinfei.resource.dbs.dao;

import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.resource.dbs.dao.mapper.ResourceSmsMapper;
import com.itxinfei.resource.dbs.entity.ResourceSms;

/**
* <p>
 * 短信配置表 数据类
 * </p>
*
* @author itxinfei（心飞为你飞）
*/
@Repository
public class ResourceSmsDao extends ItxinfeiServiceImpl<ResourceSmsMapper, ResourceSms> {

    /**
     * 通过编号获取
     * @author itxinfei（心飞为你飞）
     * @param code 编号
     * @return 短信资源
     **/
    public ResourceSms getByCode(String code) {
        return super.getOne(Wrappers.getQueryWrapper().eq(ResourceSms::getCode, code));
    }
}
