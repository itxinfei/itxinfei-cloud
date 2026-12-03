package com.itxinfei.system.dbs.dao.role.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.itxinfei.core.dbs.dbs.dao.mapper.base.ItxinfeiBaseMapper;
import com.itxinfei.system.dbs.entity.role.CoreRoleFunction;

import java.util.List;
import java.util.Map;

@Mapper
public interface CoreRoleFunctionMapper extends ItxinfeiBaseMapper<CoreRoleFunction> {

    List<Map<String,Object>> selectRoleFunctionByRoleId(Long roleId);

    Integer insertList(@Param("roleFunctions") List<CoreRoleFunction> roleFunctions);

    List<Long> selectFunctionIdInRoleIds(@Param("list") List<Long> roleIdList);

}
