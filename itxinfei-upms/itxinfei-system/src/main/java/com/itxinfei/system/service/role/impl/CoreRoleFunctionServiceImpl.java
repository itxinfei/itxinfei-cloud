package com.itxinfei.system.service.role.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.exception.throwable.ItxinfeiException;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.system.dbs.dao.role.CoreFunctionDao;
import com.itxinfei.system.dbs.dao.role.CoreRoleFunctionDao;
import com.itxinfei.system.dbs.dao.role.mapper.CoreRoleFunctionMapper;
import com.itxinfei.system.dbs.entity.role.CoreRole;
import com.itxinfei.system.dbs.entity.role.CoreRoleFunction;
import com.itxinfei.system.service.role.CoreRoleFunctionService;
import com.itxinfei.system.service.role.CoreRoleService;
import com.itxinfei.system.vo.RoleFunctionSaveVO;
import com.itxinfei.system.vo.RoleFunctionVO;

import java.util.ArrayList;
import java.util.List;

import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DATA;
import static com.itxinfei.common.constants.ServiceCodeConstants.SAVE_FAILURE;

/**
 * 角色功能服务实现
 * 
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class CoreRoleFunctionServiceImpl extends BaseServiceImpl<CoreRoleFunctionMapper, CoreRoleFunction> implements CoreRoleFunctionService {

    public final CoreRoleFunctionDao coreRoleFunctionDao;
    public final CoreFunctionDao coreFunctionDao;
	public final CoreRoleService coreRoleService;

    @Override
    public List<RoleFunctionVO> selectRoleFunctionByRoleId(Long roleId) {
        return coreRoleFunctionDao.selectRoleFunctionByRoleId(roleId);
    }

    @Override
    public boolean addRoleFunctions(RoleFunctionSaveVO roleFunctionSaveVO) {

		ItxinfeiAssert.notNull(coreRoleService.existsByField(CoreRole::getId, roleFunctionSaveVO.getRoleId()), ItxinfeiError.NotFind, NOT_FOUND_DATA);

		//先删除角色原有权限
        coreRoleFunctionDao.removeRealByRoleId(roleFunctionSaveVO.getRoleId());

        //把下级的接口权限自动给
        if (roleFunctionSaveVO.getIsAutoSaveInterface() && Fc.isNotEmpty(roleFunctionSaveVO.getFunctionIds())){
            List<Long> fIds = coreFunctionDao.getIdByParentIdInterface(roleFunctionSaveVO.getFunctionIds());
            if (Fc.isNotEmpty(fIds)){
				roleFunctionSaveVO.getFunctionIds().addAll(fIds);
            }
        }

        List<CoreRoleFunction> roleFunctions = new ArrayList<>();
        if (Fc.isNotEmpty(roleFunctionSaveVO.getFunctionIds())){
            for (Long fId : roleFunctionSaveVO.getFunctionIds().stream().distinct().toList()) {
                CoreRoleFunction roleFunction = new CoreRoleFunction();
                roleFunction.setId(Fc.randomSnowFlakeId());
                roleFunction.setFunctionId(fId);
                roleFunction.setRoleId(roleFunctionSaveVO.getRoleId());
                roleFunctions.add(roleFunction);
            }
        }

        if (roleFunctions.size() > 0){
			coreRoleFunctionDao.saveBatch(roleFunctions);
        }


		if (coreRoleService.saveTopMenu(roleFunctionSaveVO.getRoleId(), roleFunctionSaveVO.getTopMenuIds())) {
			CacheUtil.clear(CacheNames.ROLE_KEY);
			CacheUtil.clear(CacheNames.FUNCTION_KEY);
			return true;
		}
		// 让事务进行回滚
		throw new ItxinfeiException(SAVE_FAILURE);
    }

}
