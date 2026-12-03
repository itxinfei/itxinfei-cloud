package top.xinfei.resource.service.file.storage;

import cn.hutool.core.io.FileTypeUtil;
import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import top.xinfei.common.constants.DefaultValConstants;
import top.xinfei.common.enums.OssCategoryEnum;
import top.xinfei.core.exception.enums.XinfeiError;
import top.xinfei.core.exception.throwable.XinfeiAssert;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.utils.*;
import top.xinfei.resource.dbs.dao.ResourceFileDao;
import top.xinfei.resource.dbs.entity.ResourceFile;
import top.xinfei.resource.dbs.entity.ResourceOss;
import top.xinfei.resource.service.file.FileOperate;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

import static top.xinfei.common.constants.ServiceCodeConstants.*;

/**
 * 服务器文件操作实现
 * <p>
 * 将文件保存到本地服务器的文件操作实现类
 * </p>
 *
 * @author mr.g
 * @since 2020-07-28
 */
@RequiredArgsConstructor
public class ServerFileOperate implements FileOperate {

	private final ResourceOss resourceOss;
	private final ResourceFileDao resourceFileDao;

	@Override
	public ResourceFile upload(byte[] bytes, String name, Long size, Long groupId) {
		XinfeiAssert.notEmpty(resourceOss.getBucketName(), XinfeiError.Unknown,FILE_SAVE_PATH_NOT_CONFIG);

		File saveFile = FileUtil.saveFile(bytes, IdUtil.objectId(), resourceOss.getBucketName());

		ResourceFile coreFile = new ResourceFile();
		coreFile.setPath(saveFile.getAbsolutePath());
		coreFile.setName(name);
		coreFile.setStorageType(OssCategoryEnum.SERVER.name());
		coreFile.setFileType(FileTypeUtil.getType(saveFile));
		coreFile.setFileSize(size);
		coreFile.setId(Fc.randomSnowFlakeId());
		coreFile.setMark(DesUtil.encrypt(Fc.toStr(coreFile.getId()), DefaultValConstants.FILE_DES_KEY));
		coreFile.setGroupId(groupId);

		try {
			if (!resourceFileDao.save(coreFile)){
				FileUtil.deleteFile(saveFile);
				return null;
			}
		}catch (Exception e){
			FileUtil.deleteFile(saveFile);
			return null;
		}


		return coreFile;
	}

	@Override
	public Boolean download(ResourceFile coreFile) throws IOException {
		String path = coreFile.getPath();
		if(StringUtils.isBlank(path)) {
			WebUtil.getResponse().setHeader("iserror", "true");
			XinfeiAssert.createException(XinfeiError.NotFind, FILE_PATH_NOT_EXIST);
		}

		File file = new File(path);
		if (!file.exists()) {
			WebUtil.getResponse().setHeader("iserror", "true");
			XinfeiAssert.createException(XinfeiError.NotFind, FILE_NOT_EXIST);
		}
		return FileUtil.download(file, WebUtil.getResponse(),coreFile.getName());
	}

	@Override
	public byte[] getByte(ResourceFile coreFile) {
		String path = coreFile.getPath();
		XinfeiAssert.notEmpty(path,XinfeiError.Parser,FILE_PATH_NOT_EXIST);

		File file = new File(path);
		XinfeiAssert.isTrue(file.exists(),XinfeiError.NotFind,FILE_NOT_EXIST);

		return cn.hutool.core.io.FileUtil.readBytes(file);
	}

	@Override
	public Boolean deleteFile(ResourceFile tbCoreFile) {
		File file = new File(tbCoreFile.getPath());
		FileUtil.deleteFile(file);
		return true;
	}

	/**
	 * 获取文件外链
	 *
	 * @param coreFile 文件实体
	 * @return String 文件外链地址
	 * @author mr.g
	 * @since 2020-07-28
	 */
	@Override
	public String getUrl(ResourceFile coreFile) {
		String domain = StringUtil.removeAllSuffix(resourceOss.getExternalAddress(), StringPool.SLASH);
		File file = new File(coreFile.getPath());
		return StringUtil.concat(domain, StringPool.SLASH, Optional.ofNullable(file.getParentFile()).map(File::getName).orElse(StringPool.EMPTY), StringPool.SLASH, file.getName());
	}
}
