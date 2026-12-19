package com.itxinfei.user.service;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.user.dbs.entity.CoreUserRole;

import java.util.List;

/**
 * 用户角色关系
 *
 * @author itxinfei
 **/
public interface CoreUserRoleService extends BaseService<CoreUserRole> {

    /**
     * 根据用户ID查询角色ID列表
     *
     * @author itxinfei
     * @param userId 用户ID
     * @return 角色ID列表
     **/
    List<Long> queryRoleIds(Long userId);
}
