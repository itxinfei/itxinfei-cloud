package ${config.packageName}.service;

import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.core.util.rsp.Pg;
import ${config.packageName}.dbs.entity.${config.className};
import ${config.packageName}.pojo.${config.className}${config.inputSuffix};
import ${config.packageName}.pojo.${config.className}VO;

import java.util.List;
import java.util.Map;

/**
 * ${config.tableComment} 服务
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
public interface ${config.className}Service extends BaseService<${config.className}> {

    /**
     * 分页查询
     **/
    Pg<${config.className}VO> pageVo(Map<String, Object> map);

    /**
     * 详情
     **/
    ${config.className}VO getDetail(${config.pkJavaType} id);

    /**
     * 新增
     **/
    ${config.pkJavaType} create${config.className}(${config.className}${config.inputSuffix} bo);

    /**
     * 修改
     **/
    ${config.pkJavaType} update${config.className}(${config.className}${config.inputSuffix} bo);

    /**
     * 批量删除
     **/
    boolean deleteInIds(List<${config.pkJavaType}> ids);
<#if config.enableSwitch>

    /**
     * 启用停用
     **/
    boolean enable(${config.pkJavaType} id, Boolean status);
</#if>
}
