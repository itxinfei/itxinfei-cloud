package top.xinfei.user.dbs.dao;

import com.mybatisflex.core.query.QueryMethods;
import org.springframework.stereotype.Repository;
import top.xinfei.common.enums.YN01Enum;
import top.xinfei.core.dbs.dbs.dao.BaseDaoWrapper;
import top.xinfei.core.dbs.dbs.dao.XinfeiServiceImpl;
import top.xinfei.core.dbs.page.PaginationContext;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.core.util.rsp.Pg;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.user.dbs.dao.mapper.CorePostMapper;
import top.xinfei.user.dbs.entity.CorePost;
import top.xinfei.user.dbs.entity.CoreUser;
import top.xinfei.user.pojo.PostSelectVO;
import top.xinfei.user.pojo.PostVO;

import java.util.List;
import java.util.Map;

import static top.xinfei.user.dbs.entity.table.CorePostTableDef.CORE_POST;

/**
 * 岗位SQL
 *
 * @author mr.g
 */
@Repository
public class CorePostDao extends XinfeiServiceImpl<CorePostMapper, CorePost> implements BaseDaoWrapper<CorePost> {

    /**
     * 查询分页
     *
     * @author mr.g
     * @param map 查询条件
     * @return 数据
     **/
    public Pg<PostVO> pageVO(Map<String, Object> map) {
        return getMapper().pageAs(PaginationContext.page(),
                    Wrappers.getQueryWrapper(map)
                            .select(CORE_POST.DEFAULT_COLUMNS)
                            .select(QueryMethods.count(CoreUser::getId).as(PostVO::getUserNum))
                            .leftJoin(CoreUser.class).on(CorePost::getId, CoreUser::getPostId)
                            .groupBy(CorePost::getId)
                            .orderBy(CorePost::getSort).asc(),
                PostVO.class);
    }

    public List<PostSelectVO> listSelect(String name) {
        return super.listAs(Wrappers.getQueryWrapper()
                .select(CorePost::getId, CorePost::getName, CorePost::getCode)
                .eq(CorePost::getStatus, YN01Enum.Y.getValue())
                .like(CorePost::getName, name, Fc.isNoneBlank(name))
                .orderBy(CorePost::getSort, Boolean.TRUE), PostSelectVO.class);
    }
}
