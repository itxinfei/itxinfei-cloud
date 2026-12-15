package ${config.packageName}.dbs.dao;

import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.BaseDaoWrapper;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.page.PaginationContext;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.core.util.rsp.Pg;
import ${config.packageName}.dbs.dao.mapper.${config.className}Mapper;
import ${config.packageName}.dbs.entity.${config.className};
import ${config.packageName}.pojo.${config.className}VO;

import java.util.Map;

/**
 * ${config.tableComment} SQL
 * <p>
 * 由 itxinfei-gen 生成于 ${.now?string("yyyy-MM-dd HH:mm:ss")}
 *
 * @author ${config.author}
 */
@Repository
public class ${config.className}Dao extends ItxinfeiServiceImpl<${config.className}Mapper, ${config.className}>
        implements BaseDaoWrapper<${config.className}> {

    /**
     * 分页查询
     *
     * @param map 查询条件
     * @return 分页数据
     **/
    public Pg<${config.className}VO> pageVO(Map<String, Object> map) {
        return getMapper().pageAs(PaginationContext.page(),
                Wrappers.getQueryWrapper(map).orderBy(${config.className}::get${config.pkField?cap_first}).desc(),
                ${config.className}VO.class);
    }
}
