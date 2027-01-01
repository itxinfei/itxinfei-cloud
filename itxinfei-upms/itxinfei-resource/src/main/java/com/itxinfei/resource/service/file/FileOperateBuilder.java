package com.itxinfei.resource.service.file;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import com.itxinfei.common.enums.OssCategoryEnum;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.resource.dbs.dao.ResourceFileDao;
import com.itxinfei.resource.dbs.dao.ResourceOssDao;
import com.itxinfei.resource.dbs.entity.ResourceOss;
import com.itxinfei.resource.service.file.storage.*;

import java.util.Map;

import static com.itxinfei.common.constants.ServiceCodeConstants.INVALID_STORAGE_TYPE;

/**
 * 文件操作构建器
 * <p>
 * 用于获取不同类型的文件操作实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 */
@Component
@RequiredArgsConstructor
public class FileOperateBuilder {

    /**
     * FileUpload缓存池
     */
    private final Map<String, FileOperate> uploadPool;
    private final ResourceFileDao resourceFileDao;
    private final ResourceOssDao resourceOssDao;

    /**
     * 获取文件操作实现类
     *
     * @author itxinfei（心飞为你飞）
     * @param storageType 存储类型
     * @return FileOperate 文件操作实现类
     */
    public synchronized FileOperate getBuilder(String storageType) {
        FileOperate fileUpload = uploadPool.get(storageType);

        if (Fc.isEmpty(fileUpload)){
            ResourceOss resourceOss = resourceOssDao.getDefaultByCode(storageType);
            switch (OssCategoryEnum.getEnum(resourceOss.getCategory())){
                case SERVER:
                    fileUpload = new ServerFileOperate(resourceOss, resourceFileDao);
                    uploadPool.put(resourceOss.getCode(), fileUpload);
                    break;
                case FASTDFS:
                    fileUpload = new FastDfsFileOperate(resourceOss, resourceFileDao);
                    uploadPool.put(resourceOss.getCode(), fileUpload);
                    break;
                case ALI:
                    fileUpload = new OssAliFileOperate(resourceOss, resourceFileDao);
                    uploadPool.put(resourceOss.getCode(), fileUpload);
                    break;
                case QN:
                    fileUpload = new OssQnFileOperate(resourceOss, resourceFileDao);
                    uploadPool.put(resourceOss.getCode(), fileUpload);
                    break;
                case AWS:
                    fileUpload = new OssAwsFileOperate(resourceOss, resourceFileDao);
                    uploadPool.put(resourceOss.getCode(), fileUpload);
                    break;
                default:
                    break;
            }
        }

        ItxinfeiAssert.notNull(fileUpload, ItxinfeiError.Arg,INVALID_STORAGE_TYPE);
        return fileUpload;
    }

    /**
     * 删除指定类型的存储实现
     *
     * @author itxinfei（心飞为你飞）
     * @param storageType 存储类型
     */
    public void removeBuilder(String storageType) {
        uploadPool.remove(storageType);
    }
}
