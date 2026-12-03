package top.xinfei.resource.api.cache;

import top.xinfei.common.constants.CacheNames;
import top.xinfei.core.redis.cache.CacheUtil;
import top.xinfei.core.util.rsp.R;
import top.xinfei.core.util.utils.SpringUtil;
import top.xinfei.resource.api.dto.FileDTO;
import top.xinfei.resource.api.feign.FileClient;


/**
 * 文件缓存
 *
 * @author mr.g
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
