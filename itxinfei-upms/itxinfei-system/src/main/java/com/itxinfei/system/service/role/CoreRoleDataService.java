package com.itxinfei.system.service.role;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.system.dbs.entity.role.CoreRoleData;

import java.util.List;

/**
 * 角色数据服务接口
 * 
 * @author itxinfei（心飞为你飞）
 */
public interface CoreRoleDataService extends BaseService<CoreRoleData> {

	/**
	 * 获取角色数据权限
	 *
	 * @param roleIds 角色ID
	 * @return 数据权限ID
	 */
    List<Long> listDataIdByRoleId(List<Long> roleIds);
}
