package top.xinfei.system.service.dict.impl;

import cn.hutool.core.lang.tree.Tree;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.constants.XinfeiConstants;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.system.dbs.dao.dict.CoreDictDao;
import top.xinfei.system.dbs.dao.dict.CoreDictTypeDao;
import top.xinfei.system.dbs.dao.dict.mapper.CoreDictTypeMapper;
import top.xinfei.system.dbs.entity.dict.CoreDictType;
import top.xinfei.system.service.dict.CoreDictTypeService;

import java.util.List;

import static top.xinfei.common.constants.ServiceCodeConstants.CODE_EXIST;
import static top.xinfei.common.constants.ServiceCodeConstants.DELETE_CHILD;
import static top.xinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DICT_RYPE;

/**
 * 字典类型服务实现
 * 
 * @author mr.g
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
            XinfeiAssert.notTrue(coreDictTypeDao.existsByQuery(ids), XinfeiError.Business, DELETE_CHILD);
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
        dictType.setParentId(Fc.isNull(dictType.getParentId()) ? Fc.toLong(XinfeiConstants.TOP_CODE) : dictType.getParentId());

        XinfeiAssert.notTrue(coreDictTypeDao.existsByField(CoreDictType::getDictTypeCode,dictType.getDictTypeCode()), XinfeiError.Business, CODE_EXIST);
		CacheUtil.clear(CacheNames.DICT_KEY);
        return coreDictTypeDao.save(dictType);
    }

    @Override
    public Boolean updateDictType(CoreDictType dictType) {
        String code = coreDictTypeDao.getCodeById(dictType.getId());
		XinfeiAssert.notEmpty(code, XinfeiError.NotFind, NOT_FOUND_DICT_RYPE);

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
