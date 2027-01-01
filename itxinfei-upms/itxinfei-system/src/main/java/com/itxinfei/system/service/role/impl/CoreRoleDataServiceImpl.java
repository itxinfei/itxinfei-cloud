package com.itxinfei.system.service.role.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.system.dbs.dao.role.CoreRoleDataDao;
import com.itxinfei.system.dbs.dao.role.mapper.CoreRoleDataMapper;
import com.itxinfei.system.dbs.entity.role.CoreRoleData;
import com.itxinfei.system.service.role.CoreRoleDataService;

import java.util.List;

/**
 * 角色数据权限服务实现
 * 
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class CoreRoleDataServiceImpl extends BaseServiceImpl<CoreRoleDataMapper, CoreRoleData> implements CoreRoleDataService {

	private final CoreRoleDataDao coreRoleDataDao;

	@Override
	public List<Long> listDataIdByRoleId(List<Long> roleIds) {
		return coreRoleDataDao.listDataIdByRoleId(roleIds);
	}
}
