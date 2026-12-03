package top.xinfei.system.service.params.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.rsp.Pg;
import top.xinfei.core.util.rsp.R;
import top.xinfei.system.dbs.dao.params.CoreParamsDao;
import top.xinfei.system.dbs.dao.params.mapper.CoreParamsMapper;
import top.xinfei.system.dbs.entity.params.CoreParam;
import top.xinfei.system.service.params.CoreParamService;

import java.util.List;
import java.util.Map;

import static top.xinfei.common.constants.CacheNames.PARAM_KEY;
import static top.xinfei.common.constants.ServiceCodeConstants.CODE_EXIST;

/**
 * 参数服务实现
 * 
 * @author mr.g
 */
@Service
@RequiredArgsConstructor
public class CoreParamServiceImpl extends BaseServiceImpl<CoreParamsMapper, CoreParam> implements CoreParamService {

	private final CoreParamsDao coreParamsDao;

    @Override
    public String selectByCode(String code) {
        return coreParamsDao.selectValueByCode(code);
    }

	public boolean removeByIds(List<Long> ids) {
		CacheUtil.clear(PARAM_KEY);
		return coreParamsDao.removeByIds(ids);
	}

	/**
	 * 更新参数
	 *
	 * @param coreParam 参数
	 * @return 是否成功
	 */
	@Override
	public boolean updateById(CoreParam coreParam) {
		CacheUtil.clear(PARAM_KEY);
		return coreParamsDao.updateById(coreParam);
	}

	/**
	 * 保存参数
	 *
	 * @param coreParam 参数
	 * @return 是否成功
	 */
	@Override
	public Long create(CoreParam coreParam) {
		XinfeiAssert.notTrue(coreParamsDao.existsByField(CoreParam::getCode, coreParam.getCode()), XinfeiError.Business, CODE_EXIST);
		CacheUtil.clear(PARAM_KEY);
		coreParamsDao.save(coreParam);
		return coreParam.getId();
	}

	@Override
	public Pg<CoreParam> pageByMap(Map<String, Object> map) {
		return coreParamsDao.pg(Wrappers.getQueryWrapper(map).orderBy(CoreParam::getCreateTime).desc());
	}

}
