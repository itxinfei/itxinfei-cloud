package com.itxinfei.resource.service;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.resource.dbs.entity.ResourceOss;
import com.itxinfei.system.api.dto.SelectDTO;

import java.util.List;

/**
 * 对象存储服务接口
 * <p>
 * 提供对象存储相关的服务方法
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
public interface ResourceOssService extends BaseService<ResourceOss> {

    /**
     * 获取编码名称列表
     *
     * @author itxinfei（心飞为你飞）
     * @return List<SelectVO> 编码名称列表
     */
    List<SelectDTO> listCodeName();

    /**
     * 设置默认
     *
     * @author itxinfei（心飞为你飞）
     * @param id 编码
     * @return Boolean 是否成功
     */
    Boolean setDefault(Long id);
}
