package com.itxinfei.user.dbs.dao;


import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.user.dbs.dao.mapper.CoreUserRoleMapper;
import com.itxinfei.user.dbs.entity.CoreUserRole;

import java.util.List;

/**
 * @author itxinfei（心飞为你飞）
 */
@Repository
public class CoreUserRoleDao extends ItxinfeiServiceImpl<CoreUserRoleMapper, CoreUserRole> {

    /**
     * 批量删除用户的角色关系
     *
     * @author itxinfei（心飞为你飞）
     * @param userIds 用户ID列表
     * @return boolean 是否删除成功
     **/
    public boolean deleteByUserIds(List<Long> userIds) {
        return super.removeReal(Wrappers.getQueryWrapper().in(CoreUserRole::getUserId, userIds));
    }

    /**
     * 根据角色ID和用户ID列表删除用户角色关系
     *
     * @author itxinfei（心飞为你飞）
     * @param roleId 角色ID
     * @param userIds 用户ID列表
     * @return boolean 是否删除成功
     **/
    public boolean deleteByRoleAndUserIds(Long roleId, List<Long> userIds) {
        return super.removeReal(Wrappers.getQueryWrapper().eq(CoreUserRole::getRoleId, roleId).in(CoreUserRole::getUserId, userIds));
    }

    /**
     * 根据用户ID查询角色ID列表
     *
     * @author itxinfei（心飞为你飞）
     * @param userId 用户ID
     * @return 角色ID列表
     **/
    public List<Long> queryRoleIds(Long userId) {
        return super.objListAs(Wrappers.getQueryWrapper()
                .select(CoreUserRole::getRoleId)
                .eq(CoreUserRole::getUserId, userId), Long.TYPE);
    }
}
