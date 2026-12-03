package top.xinfei.system.service.role;

import top.xinfei.core.dbs.service.BaseService;
import top.xinfei.system.dbs.entity.role.CoreRoleData;

import java.util.List;

/**
 * 角色数据服务接口
 * 
 * @author mr.g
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
