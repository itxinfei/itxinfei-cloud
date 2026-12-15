package com.itxinfei.system.gen.vo;

import com.itxinfei.system.gen.model.GenFile;
import lombok.Data;

/**
 * 生成文件出参
 *
 * @author itxinfei
 */
@Data
public class GenFileVO {

    private String path;

    private String language;

    private String content;

    /**
     * 转换
     **/
    public static GenFileVO of(GenFile file) {
        GenFileVO vo = new GenFileVO();
        vo.setPath(file.getPath());
        vo.setLanguage(file.getLanguage());
        vo.setContent(file.getContent());
        return vo;
    }
}
