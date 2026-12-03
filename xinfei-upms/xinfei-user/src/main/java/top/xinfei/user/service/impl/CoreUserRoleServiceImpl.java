package top.xinfei.user.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.user.dbs.dao.CoreUserRoleDao;
import top.xinfei.user.dbs.dao.mapper.CoreUserRoleMapper;
import top.xinfei.user.dbs.entity.CoreUserRole;
import top.xinfei.user.service.CoreUserRoleService;

import java.util.List;

/**
 * 用户角色
 *
 * @author mr.g
 **/
@Service
@RequiredArgsConstructor
public class CoreUserRoleServiceImpl extends BaseServiceImpl<CoreUserRoleMapper, CoreUserRole> implements CoreUserRoleService {

    public final CoreUserRoleDao coreUserRoleDao;

    @Override
    public List<Long> queryRoleIds(Long userId) {
        return coreUserRoleDao.queryRoleIds(userId);
    }
}
