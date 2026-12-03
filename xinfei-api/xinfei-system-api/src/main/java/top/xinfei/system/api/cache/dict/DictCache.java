package top.xinfei.system.api.cache.dict;

import cn.hutool.core.text.StrPool;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.common.enums.YYZLEnum;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.rsp.R;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.SpringUtil;
import top.xinfei.core.util.utils.WebUtil;
import top.xinfei.system.api.dto.SelectDTO;
import top.xinfei.system.api.feign.DictClient;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static top.xinfei.core.util.constants.XinfeiConstants.I18N_KEY;

/**
 * 字典缓存
 *
 * @author mr.g
 **/
public class DictCache {

    private static final DictClient DICT_CLIENT;

    static {
        DICT_CLIENT = SpringUtil.getBean(DictClient.class);
    }

    /**
     * 通过字典类型和编码直接返回值
     *
     * @author mr.g
     * @param dictTypeCode 字典类型CODE
     * @param code CODE
     * @return 字典值
     **/
    public static String getDictByTypeAndCode(String dictTypeCode, String code) {
        List<SelectDTO> list = getDictByType(dictTypeCode);
        list = Fc.isNull(list)?new ArrayList<>():list;
        return list.stream()
                .filter(map -> Fc.equalsValue(map.getCode(),code))
                .map(SelectDTO::getName)
                .collect(Collectors.joining(StringPool.SPILT));
    }

    /**
     * 通过字典类型查询字典列表
     *
     * @author mr.g
     * @param dictTypeCode 字典类型CODE
     * @return 字典列表
     **/
    public static List<SelectDTO> getDictByType(String dictTypeCode) {
		String requestLocale = Fc.toStr(WebUtil.getHeader(I18N_KEY), YYZLEnum.CHINA.getValue());
        return CacheUtil.get(CacheNames.DICT_KEY, CacheNames.DICT_TYPE_KEY, requestLocale + StrPool.COLON + dictTypeCode,() -> {
            R<List<SelectDTO>> r = DICT_CLIENT.queryDictByType(dictTypeCode);
            return r.getData();
        });
    }
}
