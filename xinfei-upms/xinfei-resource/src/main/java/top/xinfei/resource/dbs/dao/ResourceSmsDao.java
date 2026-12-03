package top.xinfei.resource.dbs.dao;

import org.springframework.stereotype.Repository;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.resource.dbs.dao.mapper.ResourceSmsMapper;
import top.xinfei.resource.dbs.entity.ResourceSms;

/**
* <p>
 * 短信配置表 数据类
 * </p>
*
* @author mr.g
*/
@Repository
public class ResourceSmsDao extends XinfeiServiceImpl<ResourceSmsMapper, ResourceSms> {

    /**
     * 通过编号获取
     * @author mr.g
     * @param code 编号
     * @return 短信资源
     **/
    public ResourceSms getByCode(String code) {
        return super.getOne(Wrappers.getQueryWrapper().eq(ResourceSms::getCode, code));
    }
}
