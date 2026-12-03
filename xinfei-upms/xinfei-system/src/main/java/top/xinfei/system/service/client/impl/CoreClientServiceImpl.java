package top.xinfei.system.service.client.impl;

import cn.hutool.core.util.NumberUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.rsp.Pg;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.RandomUtil;
import top.xinfei.system.dbs.dao.client.CoreClientDao;
import top.xinfei.system.dbs.dao.client.mapper.CoreClientMapper;
import top.xinfei.system.dbs.entity.client.CoreClient;
import top.xinfei.system.service.client.CoreClientService;
import top.xinfei.system.vo.SelectIdNameVO;
import top.xinfei.system.vo.SelectVO;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static top.xinfei.common.constants.ServiceCodeConstants.CODE_EXIST;
import static top.xinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DATA;
import static top.xinfei.common.constants.ServiceCodeConstants.REFRESH_TOKEN_LESS_ACCESS_TOKEN;

/**
 * 客户端服务实现
 * 
 * @author mr.g
 */
@Service
@AllArgsConstructor
@Slf4j
public class CoreClientServiceImpl extends BaseServiceImpl<CoreClientMapper, CoreClient> implements CoreClientService {

    private CoreClientDao coreClientDao;

    @Override
    public Optional<Long> queryIdByCode(String clientCode) {
        return coreClientDao.queryIdByCode(clientCode);
    }

	@Override
	public Long createOrUpdate(CoreClient coreClient) {
		if (Fc.isNull(coreClient.getId())){
			XinfeiAssert.notTrue(coreClient.getRefreshTokenValidity() <= coreClient.getAccessTokenValidity(), XinfeiError.Arg,REFRESH_TOKEN_LESS_ACCESS_TOKEN);
			XinfeiAssert.notTrue(coreClientDao.existsByField(CoreClient::getClientCode,coreClient.getClientCode()), XinfeiError.Business, CODE_EXIST);
		}else {
			CoreClient client =coreClientDao.getById(coreClient.getId());
			XinfeiAssert.notNull(client, XinfeiError.NotFind, NOT_FOUND_DATA);

			long refreshTokenValidity = Fc.isNull(coreClient.getRefreshTokenValidity())?client.getRefreshTokenValidity():coreClient.getRefreshTokenValidity();
			long accessTokenValidity = Fc.isNull(coreClient.getAccessTokenValidity())?client.getAccessTokenValidity():coreClient.getAccessTokenValidity();
			XinfeiAssert.notTrue(refreshTokenValidity <= accessTokenValidity,XinfeiError.Arg,REFRESH_TOKEN_LESS_ACCESS_TOKEN);

			Optional<Long> idOpt  = queryIdByCode(coreClient.getClientCode());
			idOpt.ifPresent(id -> XinfeiAssert.isTrue(NumberUtil.equals(id,client.getId()), XinfeiError.Business, CODE_EXIST));
		}

		CacheUtil.clear(CacheNames.CLIENT_KEY);
		coreClientDao.saveOrUpdate(coreClient);
		return coreClient.getId();
	}

	@Override
	public Pg<CoreClient> page(Map<String, Object> map) {
		return coreClientDao.pg(Wrappers.getQueryWrapper(map).orderBy(CoreClient::getSortNum).asc());
	}

	@Override
	public List<SelectIdNameVO> select() {
		return coreClientDao.select();
	}

	@Override
	public List<SelectVO> selectCode() {
		return coreClientDao.selectCode();
	}

	@Override
    public boolean saveOrUpdate(CoreClient coreClient){
        if (Fc.isNull(coreClient.getId())){
            coreClient.setClientSecret(RandomUtil.randomString(6));
        }
        return coreClientDao.saveOrUpdate(coreClient);
    }

    @Override
    public boolean save(CoreClient coreClient){
        coreClient.setClientSecret(RandomUtil.randomString(6));
        return coreClientDao.save(coreClient);
    }
}
