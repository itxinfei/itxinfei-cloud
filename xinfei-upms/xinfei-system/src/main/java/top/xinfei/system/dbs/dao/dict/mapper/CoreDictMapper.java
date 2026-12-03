package top.xinfei.system.dbs.dao.dict.mapper;

import org.apache.ibatis.annotations.Mapper;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.system.dbs.entity.dict.CoreDict;
import top.xinfei.system.vo.DictVO;

import java.util.List;

/**
 * 字典数据访问映射器
 * 
 * @author mr.g
 */
@Mapper
public interface CoreDictMapper extends XinfeiBaseMapper<CoreDict> {

    /**
     * 查询字典列表包含是否存在下级列表
     * 
     * @author mr.g
     * @param dict 查询条件
     * @return java.util.List<top.xinfei.system.vo.DictVo> 字典列表
     */
    List<DictVO> listByType(CoreDict dict);
}
