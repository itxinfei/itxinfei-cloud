package com.itxinfei.user.service.impl;

import com.mybatisflex.core.util.UpdateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.dbs.service.impl.BaseServiceImpl;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.user.dbs.dao.CorePostDao;
import com.itxinfei.user.dbs.dao.CoreUserDao;
import com.itxinfei.user.dbs.dao.mapper.CorePostMapper;
import com.itxinfei.user.dbs.entity.CorePost;
import com.itxinfei.user.dbs.entity.CoreUser;
import com.itxinfei.user.service.CorePostService;
import com.itxinfei.user.pojo.PostSelectVO;
import com.itxinfei.user.pojo.PostVO;

import java.util.List;
import java.util.Map;

import static com.itxinfei.common.constants.ServiceCodeConstants.CODE_EXIST;

/**
 * @author itxinfei（心飞为你飞）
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
        ItxinfeiAssert.geZero(postDao.count(Wrappers.getQueryWrapper().eq(CorePost::getCode, corePost.getCode())), ItxinfeiError.Arg, CODE_EXIST);
        postDao.save(corePost);
        return corePost.getId();
    }

    @Override
    public Long editById(CorePost corePost) {
        CorePost post = postDao.getOneByField(CorePost::getCode, corePost.getCode());
        ItxinfeiAssert.notTrue(Fc.notNull(post) && Fc.notEqualsValue(post.getId(),corePost.getId()),ItxinfeiError.Arg,CODE_EXIST);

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
