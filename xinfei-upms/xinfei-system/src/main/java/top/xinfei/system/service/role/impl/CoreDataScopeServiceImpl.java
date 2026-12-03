package top.xinfei.system.service.role.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.common.enums.DataScopeTypeEnum;
import top.xinfei.common.enums.YN01Enum;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.exception.throwable.XinfeiException;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.system.api.dto.DataScopeDTO;
import top.xinfei.system.dbs.dao.client.CoreClientDao;
import top.xinfei.system.dbs.dao.role.CoreDataScopeDao;
import top.xinfei.system.dbs.dao.role.CoreRoleDao;
import top.xinfei.system.dbs.dao.role.CoreRoleDataDao;
import top.xinfei.system.dbs.dao.role.mapper.CoreDataScopeMapper;
import top.xinfei.system.dbs.entity.function.CoreDataScope;
import top.xinfei.system.dbs.entity.role.CoreRole;
import top.xinfei.system.dbs.entity.role.CoreRoleData;
import top.xinfei.system.service.role.CoreDataScopeService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import static top.xinfei.common.constants.ServiceCodeConstants.DATA_SCOPE_NOT_NULL;
import static top.xinfei.common.constants.ServiceCodeConstants.NOT_FOUND_CLIENT;
import static top.xinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DATA;

/**
 * 数据权限业务实现
 * 
 * @author mr.g
 */
@Service
@RequiredArgsConstructor
public class CoreDataScopeServiceImpl extends BaseServiceImpl<CoreDataScopeMapper, CoreDataScope> implements CoreDataScopeService {

	private final CoreDataScopeDao dataScopeDao;
    private final CoreRoleDataDao roleDataDao;
    private final CoreClientDao clientDao;
	private final CoreRoleDao coreRoleDao;

    @Override
    public Long create(CoreDataScope dataScope) {
		if (Fc.isBlank(dataScope.getScopeColumn())){
			dataScope.setScopeColumn(StringPool.ASTERISK);
		}
		if(Fc.isEmpty(dataScope.getScopeType())){
			dataScope.setScopeType(DataScopeTypeEnum.ALL.getValue());
		}
		if(Fc.isEmpty(dataScope.getAllRole())){
			dataScope.setScopeType(YN01Enum.N.getValue());
		}
		if (Fc.equals(dataScope.getScopeType(), DataScopeTypeEnum.CUSTOM.getValue())){
			XinfeiAssert.notEmpty(dataScope.getScopeValue(), XinfeiError.Arg,DATA_SCOPE_NOT_NULL);
		}

		CacheUtil.clear(CacheNames.DATASCOPE_KEY);

		dataScopeDao.save(dataScope);
        return dataScope.getId();
    }

    @Override
    public boolean roleDataScope(Long roleId, List<Long> dataIds) {
		XinfeiAssert.isTrue(coreRoleDao.existsByField(CoreRole::getId, roleId), XinfeiError.NotFind,NOT_FOUND_DATA);

		CacheUtil.clear(CacheNames.DATASCOPE_KEY);
		CacheUtil.clear(CacheNames.ROLE_KEY);

        roleDataDao.removeRealByRoleId(roleId);
        if (dataIds.size() > 0) {
            List<CoreRoleData> list = new ArrayList<>();
            dataIds.forEach(dataId -> {
				CoreRoleData roleData = new CoreRoleData();
                roleData.setDataId(dataId);
                roleData.setRoleId(roleId);
                list.add(roleData);
            });
            return roleDataDao.saveBatch(list);
        }

        return true;
    }

    @Override
    public List<DataScopeDTO> getDataScopeByRole(List<Long> roleIds, String clientCode) {
		Long clientId = clientDao.queryIdByCode(clientCode).orElseThrow(()->new XinfeiException(XinfeiError.NotFind.getCode(), NOT_FOUND_CLIENT));
        return dataScopeDao.getDataScopeByRole(roleIds, clientId, null);
    }

    @Override
    public List<DataScopeDTO> getDataScopeByRoleAndMenu(List<Long> roleIds, String menuCode) {
        List<DataScopeDTO> list = dataScopeDao.getDataScopeByRole(roleIds, null, menuCode);
        return list.stream().sorted(Comparator.comparingInt(DataScopeDTO::getAllRole)).collect(Collectors.toList());
    }

}
