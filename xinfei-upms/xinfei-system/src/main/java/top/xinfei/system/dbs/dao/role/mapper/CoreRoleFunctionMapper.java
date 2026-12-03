package top.xinfei.system.dbs.dao.role.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import top.xinfei.core.dbs.dbs.dao.mapper.base.XinfeiBaseMapper;
import top.xinfei.system.dbs.entity.role.CoreRoleFunction;

import java.util.List;
import java.util.Map;

@Mapper
public interface CoreRoleFunctionMapper extends XinfeiBaseMapper<CoreRoleFunction> {

    List<Map<String,Object>> selectRoleFunctionByRoleId(Long roleId);

    Integer insertList(@Param("roleFunctions") List<CoreRoleFunction> roleFunctions);

    List<Long> selectFunctionIdInRoleIds(@Param("list") List<Long> roleIdList);

}
