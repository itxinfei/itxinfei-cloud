package ${config.packageName}.service.impl;

import com.mybatisflex.core.util.UpdateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.core.util.utils.BeanUtil;
import com.itxinfei.core.util.utils.Fc;
import ${config.packageName}.dbs.dao.${config.className}Dao;
import ${config.packageName}.dbs.dao.mapper.${config.className}Mapper;
import ${config.packageName}.dbs.entity.${config.className};
import ${config.packageName}.pojo.${config.className}${config.inputSuffix};
import ${config.packageName}.pojo.${config.className}VO;
import ${config.packageName}.service.${config.className}Service;

import java.util.List;
import java.util.Map;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;

/**
 * ${config.tableComment} 服务实现
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
@Service
@RequiredArgsConstructor
public class ${config.className}ServiceImpl extends BaseServiceImpl<${config.className}Mapper, ${config.className}>
        implements ${config.className}Service {

    private final ${config.className}Dao ${config.entityVar}Dao;

    @Override
    public Pg<${config.className}VO> pageVo(Map<String, Object> map) {
        return ${config.entityVar}Dao.pageVO(map);
    }

    @Override
    public ${config.className}VO getDetail(${config.pkJavaType} id) {
        ${config.className} entity = ${config.entityVar}Dao.getById(id);
        return entity == null ? null : BeanUtil.copyProperties(entity, ${config.className}VO.class);
    }

    @Override
    public ${config.pkJavaType} create${config.className}(${config.className}${config.inputSuffix} bo) {
<#if config.uniqueCheck>
        ItxinfeiAssert.geZero(${config.entityVar}Dao.count(Wrappers.getQueryWrapper()
                .eq(${config.className}::get${config.uniqueField.javaField?cap_first}, bo.get${config.uniqueField.javaField?cap_first}())),
                ItxinfeiError.Arg, CODE_EXIST);
</#if>
        ${config.className} entity = BeanUtil.copyProperties(bo, ${config.className}.class);
        ${config.entityVar}Dao.save(entity);
        return entity.getId();
    }

    @Override
    public ${config.pkJavaType} update${config.className}(${config.className}${config.inputSuffix} bo) {
<#if config.uniqueCheck>
        ${config.className} exists = ${config.entityVar}Dao.getOneByField(
                ${config.className}::get${config.uniqueField.javaField?cap_first}, bo.get${config.uniqueField.javaField?cap_first}());
        ItxinfeiAssert.notTrue(exists != null && Fc.notEqualsValue(exists.getId(), bo.getId()),
                ItxinfeiError.Arg, CODE_EXIST);
</#if>
        ${config.className} entity = BeanUtil.copyProperties(bo, ${config.className}.class);
        ${config.entityVar}Dao.updateById(entity);
        return bo.getId();
    }

    @Override
    public boolean deleteInIds(List<${config.pkJavaType}> ids) {
        return ${config.entityVar}Dao.removeByIds(ids);
    }
<#if config.enableSwitch>

    @Override
    public boolean enable(${config.pkJavaType} id, Boolean status) {
        return ${config.entityVar}Dao.updateById(UpdateEntity.ofNotNull(new ${config.className}())
                .setId(id)
                .set${config.enableField.javaField?cap_first}(status));
    }
</#if>
}
