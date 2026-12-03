package top.xinfei.system.service.role.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.system.dbs.dao.role.CoreRoleDataDao;
import top.xinfei.system.dbs.dao.role.mapper.CoreRoleDataMapper;
import top.xinfei.system.dbs.entity.role.CoreRoleData;
import top.xinfei.system.service.role.CoreRoleDataService;

import java.util.List;

/**
 * 角色数据权限服务实现
 * 
 * @author mr.g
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
