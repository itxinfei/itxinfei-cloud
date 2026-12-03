package top.xinfei.user.service.impl;

import com.mybatisflex.core.util.UpdateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import top.xinfei.common.constants.CacheNames;
import top.xinfei.core.dbs.service.impl.BaseServiceImpl;
import top.xinfei.core.dbs.support.Wrappers;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.rsp.Pg;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.user.dbs.dao.CorePostDao;
import top.xinfei.user.dbs.dao.CoreUserDao;
import top.xinfei.user.dbs.dao.mapper.CorePostMapper;
import top.xinfei.user.dbs.entity.CorePost;
import top.xinfei.user.dbs.entity.CoreUser;
import top.xinfei.user.service.CorePostService;
import top.xinfei.user.pojo.PostSelectVO;
import top.xinfei.user.pojo.PostVO;

import java.util.List;
import java.util.Map;

import static top.xinfei.common.constants.ServiceCodeConstants.CODE_EXIST;

/**
 * @author mr.g
 */
@Service
@RequiredArgsConstructor
public class CorePostServiceImpl extends BaseServiceImpl<CorePostMapper, CorePost> implements CorePostService {

    private final CorePostDao postDao;
    private final CoreUserDao userDao;

    @Override
    public Pg<PostVO> pageVo(Map<String, Object> map) {
        return postDao.pageVO(map);
    }

    @Override
    public boolean deleteInIds(List<Long> ids) {
        if (postDao.removeRealByIds(ids)){
            userDao.update(UpdateEntity.of(CoreUser.class).setPostId(null), Wrappers.getQueryWrapper().in(CoreUser::getPostId, ids));
            CacheUtil.clear(CacheNames.POST_KEY);
            return true;
        }
        return false;
    }

    @Override
    public List<PostSelectVO> listSelect(String name) {
        return postDao.listSelect(name);
    }

    @Override
    public Long createPost(CorePost corePost) {
        XinfeiAssert.geZero(postDao.count(Wrappers.getQueryWrapper().eq(CorePost::getCode, corePost.getCode())), XinfeiError.Arg, CODE_EXIST);
        postDao.save(corePost);
        return corePost.getId();
    }

    @Override
    public Long editById(CorePost corePost) {
        CorePost post = postDao.getOneByField(CorePost::getCode, corePost.getCode());
        XinfeiAssert.notTrue(Fc.notNull(post) && Fc.notEqualsValue(post.getId(),corePost.getId()),XinfeiError.Arg,CODE_EXIST);

        if (postDao.updateById(UpdateEntity.ofNotNull(corePost)
                .setDescribe(corePost.getDescribe())
                .setCondition(corePost.getCondition()))) {
            CacheUtil.clear(CacheNames.POST_KEY);
        }
        return corePost.getId();
    }

	@Override
	public boolean enable(Long id, Boolean status) {
		return postDao.updateById(UpdateEntity.ofNotNull(new CorePost()).setId(id).setStatus(status));
	}
}
