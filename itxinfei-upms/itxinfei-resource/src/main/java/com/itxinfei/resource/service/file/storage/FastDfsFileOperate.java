package com.itxinfei.resource.service.file.storage;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.io.IoUtil;
import lombok.RequiredArgsConstructor;
import com.itxinfei.common.constants.DefaultValConstants;
import com.itxinfei.common.enums.OssCategoryEnum;
import com.itxinfei.core.exception.enums.ItxinfeiError;
import com.itxinfei.core.exception.throwable.ItxinfeiAssert;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.utils.*;
import com.itxinfei.resource.dbs.dao.ResourceFileDao;
import com.itxinfei.resource.dbs.entity.ResourceFile;
import com.itxinfei.resource.dbs.entity.ResourceOss;
import com.itxinfei.resource.service.file.FileOperate;
import com.itxinfei.resource.utils.FileDfsUtil;

import java.io.IOException;

import static com.itxinfei.common.constants.ServiceCodeConstants.FILE_NOT_EXIST;

/**
 * FastDFS文件操作实现
 * <p>
 * 使用FastDFS分布式文件系统进行文件存储的实现类
 * </p>
 *
 * @author itxinfei（心飞为你飞）
 * @since 2020-07-28
 */
@RequiredArgsConstructor
public class FastDfsFileOperate implements FileOperate {

	private final ResourceOss resourceOss;
	private final ResourceFileDao resourceFileDao;


	@Override
	public ResourceFile upload(byte[] bytes, String name, Long size, Long groupId) {
		String type = FileTypeUtil.getType(IoUtil.toStream(bytes), name);

		String dfsPath = FileDfsUtil.upload(bytes, size, type);
		ResourceFile file = new ResourceFile();
		file.setFileType(type);
		file.setFileSize(size);
		file.setId(Fc.randomSnowFlakeId());
		file.setMark(DesUtil.encrypt(Fc.toStr(file.getId()), DefaultValConstants.FILE_DES_KEY));
		file.setStorageType(OssCategoryEnum.FASTDFS.name());
		file.setPath(dfsPath);
		file.setName(name);
		file.setGroupId(groupId);

		try {
			if (!resourceFileDao.save(file)){
				FileDfsUtil.deleteFile(dfsPath);
				return null;
			}
		}catch (Exception e){
			FileDfsUtil.deleteFile(dfsPath);
			return null;
		}

		return file;
	}

	@Override
	public Boolean download(ResourceFile coreFile) throws IOException {
		ItxinfeiAssert.notEmpty(coreFile.getPath(), ItxinfeiError.NotFind, FILE_NOT_EXIST);
		byte[] bytes = FileDfsUtil.downloadFile(coreFile.getPath());
		return FileUtil.download(bytes, WebUtil.getResponse(), coreFile.getName());
	}

	@Override
	public byte[] getByte(ResourceFile coreFile) {
		ItxinfeiAssert.notEmpty(coreFile.getPath(), ItxinfeiError.NotFind, FILE_NOT_EXIST);
		return FileDfsUtil.downloadFile(coreFile.getPath());
	}

	@Override
	public Boolean deleteFile(ResourceFile coreFile) {
		ItxinfeiAssert.notEmpty(coreFile.getPath(), ItxinfeiError.NotFind, FILE_NOT_EXIST);
		return FileDfsUtil.deleteFile(coreFile.getPath());
	}

	/**
	 * 获取文件外链
	 *
	 * @param coreFile 文件实体
	 * @return String 文件外链地址
	 * @author itxinfei（心飞为你飞）
	 * @since 2020-07-28
	 */
	@Override
	public String getUrl(ResourceFile coreFile) {
		String domain = StringUtil.removeAllSuffix(resourceOss.getExternalAddress(), StringPool.SLASH);
		return domain+coreFile.getPath();
	}
}
