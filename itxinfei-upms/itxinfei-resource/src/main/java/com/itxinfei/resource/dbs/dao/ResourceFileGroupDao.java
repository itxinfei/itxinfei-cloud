package com.itxinfei.resource.dbs.dao;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.resource.dbs.dao.mapper.ResourceFileGroupMapper;
import com.itxinfei.resource.dbs.entity.ResourceFileGroupDO;

import java.util.List;
import java.util.Map;

/**
 * 文件分组管理
 *
 * @author itxinfei（心飞为你飞）
 */
@Repository
@RequiredArgsConstructor
public class ResourceFileGroupDao extends ItxinfeiServiceImpl<ResourceFileGroupMapper, ResourceFileGroupDO> {

    /**
     * 查询文件分组
     *
     * @author itxinfei（心飞为你飞）
     * @param map 查询条件
     * @return List<ResourceFileGroupDO> 分页结果
     */
    public List<ResourceFileGroupDO> list(Map<String, Object> map) {
        return super.list(Wrappers.getQueryWrapper(map).orderBy(ResourceFileGroupDO::getCreateTime).desc());
    }

}
