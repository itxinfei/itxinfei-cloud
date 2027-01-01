package com.itxinfei.resource.api.cache;

import com.itxinfei.common.constants.CacheNames;
import com.itxinfei.core.redis.cache.CacheUtil;
import com.itxinfei.core.util.rsp.R;
import com.itxinfei.core.util.utils.SpringUtil;
import com.itxinfei.resource.api.dto.FileDTO;
import com.itxinfei.resource.api.feign.FileClient;


/**
 * 文件缓存
 *
 * @author itxinfei（心飞为你飞）
 */
public class FileCache {

    private static final FileClient FILE_CLIENT;

    static {
        FILE_CLIENT = SpringUtil.getBean(FileClient.class);
    }

    public static FileDTO getFileDetail(Long id) {
        return CacheUtil.get(CacheNames.FILE_KEY,CacheNames.FILE_BASE_KEY, id,() -> {
            R<FileDTO> r = FILE_CLIENT.getFileDetail(id);
            return r.getData();
        });
    }
}
