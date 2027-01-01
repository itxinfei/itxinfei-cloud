package com.itxinfei.system.service.dict.impl;

import cn.hutool.core.lang.tree.Tree;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.system.dbs.dao.dict.CoreDictDao;
import com.itxinfei.system.dbs.dao.dict.CoreDictTypeDao;
import com.itxinfei.system.dbs.dao.dict.mapper.CoreDictTypeMapper;
import com.itxinfei.system.dbs.entity.dict.CoreDictType;
import com.itxinfei.system.service.dict.CoreDictTypeService;

import java.util.List;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;
import static com.itxinfei.common.constants.ServiceCodeConstants.DELETE_CHILD;
import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DICT_RYPE;

/**
 * 字典类型服务实现
 * 
 * @author itxinfei（心飞为你飞）
 */
@Service
@AllArgsConstructor
public class CoreDictTypeServiceImpl extends BaseServiceImpl<CoreDictTypeMapper, CoreDictType> implements CoreDictTypeService {

    private CoreDictTypeDao coreDictTypeDao;
    private CoreDictDao coreDictDao;

    @Override
    public List<Tree<Long>> tree() {
        return coreDictTypeDao.tree();
    }

    @Override
    public Boolean deleteDictType(List<Long> ids) {
        List<String> listCode = coreDictTypeDao.listCodeByIds(ids);
        if (listCode.size() > 0){
            ItxinfeiAssert.notTrue(coreDictTypeDao.existsByQuery(ids), ItxinfeiError.Business, DELETE_CHILD);
        }

        if (coreDictTypeDao.removeByIdsDel(ids)){
			coreDictDao.removeByTypeCode(listCode);
			CacheUtil.clear(CacheNames.DICT_KEY);
            return true;
        }else {
            return false;
        }
    }

    @Override
    public Boolean addDictType(CoreDictType dictType) {
        dictType.setParentId(Fc.isNull(dictType.getParentId()) ? Fc.toLong(ItxinfeiConstants.TOP_CODE) : dictType.getParentId());

        ItxinfeiAssert.notTrue(coreDictTypeDao.existsByField(CoreDictType::getDictTypeCode,dictType.getDictTypeCode()), ItxinfeiError.Business, CODE_EXIST);
		CacheUtil.clear(CacheNames.DICT_KEY);
        return coreDictTypeDao.save(dictType);
    }

    @Override
    public Boolean updateDictType(CoreDictType dictType) {
        String code = coreDictTypeDao.getCodeById(dictType.getId());
		ItxinfeiAssert.notEmpty(code, ItxinfeiError.NotFind, NOT_FOUND_DICT_RYPE);

        if (coreDictTypeDao.updateById(dictType)){
            if (Fc.isNotBlank(dictType.getDictTypeCode())){
				coreDictDao.updateDictTypeCode(dictType.getDictTypeCode(), code);
            }
			CacheUtil.clear(CacheNames.DICT_KEY);
            return true;
        }
        return false;
    }

}
