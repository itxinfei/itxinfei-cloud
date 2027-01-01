package com.itxinfei.system.service.org.impl;

import cn.hutool.core.lang.tree.Tree;
import cn.hutool.core.util.NumberUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.StringUtil;
import com.itxinfei.system.dbs.dao.org.CoreOrgDao;
import com.itxinfei.system.dbs.dao.org.mapper.CoreOrgMapper;
import com.itxinfei.system.dbs.entity.org.CoreOrg;
import com.itxinfei.system.service.org.CoreOrgService;
import com.itxinfei.system.vo.OrgVO;

import java.util.List;
import java.util.Map;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;

/**
 * 组织机构服务实现
 * 
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CoreOrgServiceImpl extends BaseServiceImpl<CoreOrgMapper, CoreOrg> implements CoreOrgService {

    private final CoreOrgDao coreOrgDao;

    @Override
    public List<OrgVO> listLazyByParent(Map<String, Object> map) {
		map.putIfAbsent("parentId_eq", ItxinfeiConstants.TOP_CODE_LONG);
		return coreOrgDao.listLazy(map);
    }

	@Override
	public List<OrgVO> pageTop(Map<String, Object> map) {
		map.put("parentId_eq", ItxinfeiConstants.TOP_CODE_LONG);
		return coreOrgDao.listLazy(map);
	}

    @Override
    public Long create(CoreOrg coreOrg) {
        ItxinfeiAssert.notTrue(coreOrgDao.existsByField(CoreOrg::getCode,coreOrg.getCode()), ItxinfeiError.Business, CODE_EXIST);

        if (Fc.isNull(coreOrg.getParentId()) || Fc.equalsValue(coreOrg.getParentId(), ItxinfeiConstants.TOP_CODE_LONG)){
            coreOrg.setParentId(Fc.toLong(ItxinfeiConstants.TOP_CODE));
            coreOrg.setAncestorId(ItxinfeiConstants.TOP_CODE);
        } else {
            coreOrg.setAncestorId(Fc.toStr(coreOrg.getParentId()).concat(StringPool.COMMA).concat(Fc.toStr(coreOrgDao.getById(coreOrg.getParentId()).getAncestorId())));
        }
		CacheUtil.clear(CacheNames.ORG_KEY);
        coreOrgDao.save(coreOrg);
		return coreOrg.getId();
    }

    @Override
    public long countByParentids(List<Long> ids) {
        return coreOrgDao.countInField(CoreOrg::getParentId, ids);
    }

    @Override
    public Boolean update(CoreOrg coreOrg) {
        CoreOrg org = coreOrgDao.getById(coreOrg.getId());

        if (StringUtils.isNotBlank(coreOrg.getCode())){
            CoreOrg tbCoreOrg = coreOrgDao.getOneByField(CoreOrg::getCode, coreOrg.getCode());
            if (tbCoreOrg != null && !NumberUtil.equals(tbCoreOrg.getId(),coreOrg.getId())){
                ItxinfeiAssert.createException(ItxinfeiError.Business, CODE_EXIST);
            }
        }

        if (Fc.notNull(coreOrg.getParentId())){
            coreOrg.setAncestorId(StringUtil.replace(org.getAncestorId(),Fc.toStr(org.getParentId()),Fc.toStr(coreOrg.getParentId())));
        }

		CacheUtil.clear(CacheNames.ORG_KEY);
        return coreOrgDao.updateById(coreOrg);
    }

    @Override
    public List<Tree<Long>> tree(Map<String, Object> map) {
        return coreOrgDao.tree(map);
    }

    @Override
    public List<Tree<Long>> tree(Long parentId, Map<String, Object> map) {
        return coreOrgDao.tree(parentId, map);
    }

    @Override
    public List<Long> queryChildIdById(Long id) {
        return coreOrgDao.queryChildIdById(id);
    }

}
