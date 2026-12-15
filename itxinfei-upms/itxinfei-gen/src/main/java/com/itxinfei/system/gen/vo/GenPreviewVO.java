package com.itxinfei.system.gen.vo;

import com.itxinfei.system.gen.pojo.GenConfigBO;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 预览出参
 *
 * @author itxinfei
 */
@Data
public class GenPreviewVO {

    private String tableName;

    /**
     * 规范化后的配置，下载时原样回传
     **/
    private GenConfigBO config;

    private List<GenFileVO> files = new ArrayList<>();

    private List<GenWarningVO> warnings = new ArrayList<>();
}
