package com.itxinfei.system.service.dict.impl;

import cn.hutool.core.lang.tree.Tree;
import com.itxinfei.core.util.utils.NumberUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.common.enums.YYZLEnum;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.WebUtil;
import com.itxinfei.system.api.dto.SelectDTO;
import com.itxinfei.system.dbs.dao.dict.CoreDictDao;
import com.itxinfei.system.dbs.dao.dict.CoreDictTypeDao;
import com.itxinfei.system.dbs.dao.dict.mapper.CoreDictMapper;
import com.itxinfei.system.dbs.entity.dict.CoreDict;
import com.itxinfei.system.dbs.entity.dict.CoreDictType;
import com.itxinfei.system.service.dict.CoreDictService;
import com.itxinfei.system.vo.DictVO;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;
import static com.itxinfei.common.constants.ServiceCodeConstants.DELETE_CHILD;
import static com.itxinfei.common.constants.ServiceCodeConstants.DICT_EXIST_CHILD;
import static com.itxinfei.common.constants.ServiceCodeConstants.NOT_FOUND_DICT_RYPE;
import static com.itxinfei.common.enums.YYZLEnum.CHINA;
import static com.itxinfei.core.util.constants.ItxinfeiConstants.I18N_KEY;
import static com.itxinfei.core.util.constants.ItxinfeiConstants.TOP_CODE;

/**
 * 字典服务实现
 * 
 * @author itxinfei（心飞为你飞）
 */
@Service
@RequiredArgsConstructor
public class CoreDictServiceImpl extends BaseServiceImpl<CoreDictMapper, CoreDict> implements CoreDictService {

    private final CoreDictDao dictDao;
	private final CoreDictTypeDao dictTypeDao;

    @Override
    public Long saveDict(CoreDict dict) {
		ItxinfeiAssert.isTrue(dictTypeDao.existsByField(CoreDictType::getDictTypeCode, dict.getDictTypeCode()), ItxinfeiError.NotFind, NOT_FOUND_DICT_RYPE);

        CoreDict coreDict = dictDao.getByDictTypeCode(dict.getDictTypeCode(),dict.getCode());
        if(Fc.isNull(dict.getId())){
            dict.setLocale(Fc.isBlank(dict.getLocale()) ? CHINA.getValue() :dict.getLocale());
            dict.setIsStop(Fc.isNull(dict.getIsStop()) ? Boolean.FALSE : dict.getIsStop());
            dict.setParentId(Fc.notNull(dict.getParentId()) ? dict.getParentId() : Fc.toLong(TOP_CODE));
            ItxinfeiAssert.notTrue(coreDict != null, ItxinfeiError.Business,CODE_EXIST);
        }else {
            ItxinfeiAssert.notTrue(coreDict != null && !NumberUtil.equals(dict.getId(),coreDict.getId()), ItxinfeiError.Business,CODE_EXIST);
        }

		CacheUtil.clear(CacheNames.DICT_KEY);
        dictDao.saveOrUpdate(dict);
		return dict.getId();
    }

    @Override
    public List<DictVO> listByType(Map<String, Object> map) {
        return dictDao.listByType(map);
    }

	@Override
	public Pg<DictVO> pageByType(Map<String, Object> map) {
		return dictDao.pageByType(map);
	}

    @Override
    public List<SelectDTO> listByTypeCode(String dictTypeCode) {
        String requestLocale = YYZLEnum.CHINA.getValue();
        if (Fc.notNull(WebUtil.getRequest())){
            requestLocale = Fc.toStr(Objects.requireNonNull(WebUtil.getRequest()).getHeader(I18N_KEY), YYZLEnum.CHINA.getValue());
        }
        return dictDao.listSelect(dictTypeCode, requestLocale);
    }


	@Override
	public boolean stopDict(Long id, Boolean status) {
		ItxinfeiAssert.notTrue(dictDao.existsByParentIdNoStop(id), ItxinfeiError.Business, DICT_EXIST_CHILD);
		CacheUtil.clear(CacheNames.DICT_KEY);
		return dictDao.stop(id, status);
	}

	@Override
	public boolean removeByIds(List<Long> ids) {
		ItxinfeiAssert.notTrue(dictDao.existsByParentIds(ids), ItxinfeiError.Business, DELETE_CHILD);
		CacheUtil.clear(CacheNames.DICT_KEY);
		return dictDao.removeRealByIds(ids);
	}

	@Override
	public List<Tree<Long>> tree(String dictTypeCode) {
		return dictDao.treeByType(dictTypeCode);
	}

	/**
	 * 字典选择框
	 *
	 * @param dictTypeCode 字典类型编码
	 * @return 字典选择框
	 * @author itxinfei（心飞为你飞）
	 */
	@Override
	public List<Tree<Long>> dictSelect(String dictTypeCode) {
		List<Tree<Long>> treeList =  dictDao.dictSelect(dictTypeCode);
		convertTreeValue(treeList);
		return treeList;
	}

	/**
	 * 递归转换树节点中value字段为真实数据类型
	 *
	 * @param treeList 树列表
	 */
	private void convertTreeValue(List<Tree<Long>> treeList) {
		if (treeList == null) {
			return;
		}
		for (Tree<Long> tree : treeList) {
			Object value = tree.get("value");
			if (value instanceof String) {
				tree.put("value", convertValueType((String) value));
			}
			convertTreeValue(tree.getChildren());
		}
	}

	/**
	 * 智能识别字符串值并转换为真实类型
	 * <p>
	 * 转换优先级：Boolean > Integer > String
	 * 布尔值仅识别 "true" 和 "false"（不区分大小写）
	 * 整数识别标准Java数字格式（不含前导零，支持负号）
	 * </p>
	 *
	 * @param value 字符串值
	 * @return 转换后的值
	 */
	private Object convertValueType(String value) {
		if ("true".equalsIgnoreCase(value)) {
			return Boolean.TRUE;
		}
		if ("false".equalsIgnoreCase(value)) {
			return Boolean.FALSE;
		}
		if (NumberUtil.isCompleteInteger(value)) {
			return Integer.parseInt(value);
		}
		return value;
	}

}
