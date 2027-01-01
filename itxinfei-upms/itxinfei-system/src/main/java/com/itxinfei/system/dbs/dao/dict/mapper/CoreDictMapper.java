package com.itxinfei.system.dbs.dao.dict.mapper;

import org.apache.ibatis.annotations.Mapper;
import com.itxinfei.core.dbs.dbs.dao.mapper.base.ItxinfeiBaseMapper;
import com.itxinfei.system.dbs.entity.dict.CoreDict;
import com.itxinfei.system.vo.DictVO;

import java.util.List;

/**
 * 字典数据访问映射器
 * 
 * @author itxinfei（心飞为你飞）
 */
@Mapper
public interface CoreDictMapper extends ItxinfeiBaseMapper<CoreDict> {

    /**
     * 查询字典列表包含是否存在下级列表
     * 
     * @author itxinfei（心飞为你飞）
     * @param dict 查询条件
     * @return java.util.List<com.itxinfei.system.vo.DictVo> 字典列表
     */
    List<DictVO> listByType(CoreDict dict);
}
