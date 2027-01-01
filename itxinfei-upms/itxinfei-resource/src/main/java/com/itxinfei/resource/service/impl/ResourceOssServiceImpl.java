package com.itxinfei.resource.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.resource.dbs.dao.ResourceOssDao;
import com.itxinfei.resource.dbs.dao.mapper.ResourceOssMapper;
import com.itxinfei.resource.dbs.entity.ResourceOss;
import com.itxinfei.resource.service.ResourceOssService;
import com.itxinfei.system.api.dto.SelectDTO;

import java.util.List;

/**
 * 对象存储服务实现类
 * <p>
 * 提供对象存储服务的具体实现
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class ResourceOssServiceImpl extends BaseServiceImpl<ResourceOssMapper, ResourceOss> implements ResourceOssService {

    private final ResourceOssDao resourceOssDao;

    /**
     * 获取编码名称列表
     *
     * @author itxinfei（心飞为你飞）
     * @return List<SelectVO> 编码名称列表
     */
    @Override
    public List<SelectDTO> listCodeName() {
        return resourceOssDao.listCodeName();
    }

    /**
     * 设置默认
     *
     * @author itxinfei（心飞为你飞）
     * @param id 编码
     * @return Boolean 是否成功
     */
    @Override
    public Boolean setDefault(Long id) {
        resourceOssDao.updateChain().set(ResourceOss::getIsDefault, false).update();
        return resourceOssDao.updateChain().set(ResourceOss::getIsDefault, true).eq(ResourceOss::getId, id).update();
    }
}
