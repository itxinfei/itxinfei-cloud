package com.itxinfei.resource.dbs.dao;

import com.mybatisflex.core.util.UpdateEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import com.itxinfei.core.dbs.dbs.dao.ItxinfeiServiceImpl;
import com.itxinfei.core.dbs.page.PaginationContext;
import com.itxinfei.core.dbs.support.Wrappers;
import com.itxinfei.core.util.rsp.Pg;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.GuavaCache;
import com.itxinfei.core.util.utils.MapUtil;
import com.itxinfei.resource.dbs.dao.mapper.ResourceFileMapper;
import com.itxinfei.resource.dbs.entity.ResourceFile;
import com.itxinfei.resource.dbs.entity.ResourceOss;
import com.itxinfei.resource.pojo.MoveBO;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 文件管理
 *
 * @author itxinfei（心飞为你飞）
 */
@Repository
@RequiredArgsConstructor
public class ResourceFileDao extends ItxinfeiServiceImpl<ResourceFileMapper, ResourceFile> {

    private final ResourceOssDao resourceOssDao;
    private final GuavaCache<ResourceOss> cache = GuavaCache.getInstance(5L, TimeUnit.MINUTES);

    public Pg<ResourceFile> listPage(Map<String, Object> map) {
		Pg<ResourceFile> page = getMapper().page(PaginationContext.page(), Wrappers.getQueryWrapper(map).orderBy(ResourceFile::getCreateTime).desc());
        page.getList().forEach(f->{
            if (!MapUtil.containsKey(f.getParams(), "storageType") || Fc.isBlank(MapUtil.getStr(f.getParams(), "storageType"))){
                Map<String, Object> mapParams = f.getParams();
                if (Fc.isNull(mapParams)){
                    mapParams = new HashMap<>(1);
                }
                ResourceOss resourceOss = cache.isExist(f.getStorageType()) ? cache.get(f.getStorageType())
                        : resourceOssDao.getByCode(f.getStorageType());
                if (Fc.notNull(resourceOss)){
                    mapParams.put("storageType", resourceOss.getName());
                    f.setParams(mapParams);
                    cache.put(f.getStorageType(), resourceOss);
                }
            }
        });
        return page;
    }

	public byte[] getContentById(Long id) {
		return super.getObjAs(Wrappers.getQueryWrapper()
				.select(ResourceFile::getContent)
				.eq(ResourceFile::getId, id), byte[].class);
	}

	public ResourceFile detailFile(Long id) {
		return super.getOne(Wrappers.getQueryWrapper()
				.select(ResourceFile::getPath,ResourceFile::getContent,ResourceFile::getName,ResourceFile::getStorageType)
				.eq(ResourceFile::getId,id));
	}

	/**
	 * 移动文件
	 *
	 * @param moveBO 移动参数
	 * @return 是否成功
	 */
	public boolean move(MoveBO moveBO) {
		return super.update(UpdateEntity.of(ResourceFile.class).setGroupId(moveBO.getGroupId()), Wrappers.getQueryWrapper().in(ResourceFile::getId, moveBO.getIds()));
	}

	/**
	 * 移除分组
	 *
	 * @param groupId 分组ID
	 */
	public void moveUnGroup(Long groupId) {
		super.update(UpdateEntity.of(ResourceFile.class).setGroupId(null), Wrappers.getQueryWrapper().eq(ResourceFile::getGroupId, groupId));
	}
}
