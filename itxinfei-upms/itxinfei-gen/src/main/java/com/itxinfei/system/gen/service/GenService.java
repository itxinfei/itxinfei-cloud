package com.itxinfei.system.gen.service;

import com.itxinfei.system.gen.pojo.GenConfigBO;
import com.itxinfei.system.gen.vo.GenConfigVO;
import com.itxinfei.system.gen.vo.GenPreviewVO;
import com.itxinfei.system.gen.vo.GenTableVO;

import java.util.List;

/**
 * 代码生成服务
 *
 * @author itxinfei
 */
public interface GenService {

    /**
     * 生成器配置
     **/
    GenConfigVO getConfig();

    /**
     * 表清单
     *
     * @param tableName       表名关键字
     * @param tableComment    注释关键字
     * @param includeInternal 是否包含内部表
     **/
    List<GenTableVO> listTables(String tableName, String tableComment, Boolean includeInternal);

    /**
     * 表元数据
     **/
    GenTableVO getTable(String tableName);

    /**
     * 在线预览
     **/
    GenPreviewVO preview(GenConfigBO config);

    /**
     * 下载 zip
     **/
    byte[] download(GenConfigBO config);
}
