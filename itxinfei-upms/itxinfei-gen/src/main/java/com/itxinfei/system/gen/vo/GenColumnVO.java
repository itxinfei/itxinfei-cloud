package com.itxinfei.system.gen.vo;

import com.itxinfei.core.util.utils.BeanUtil;
import com.itxinfei.system.gen.model.GenColumn;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 列元数据出参
 *
 * @author itxinfei
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GenColumnVO extends GenColumn {

    /**
     * 转换
     **/
    public static GenColumnVO of(GenColumn column) {
        return BeanUtil.copyProperties(column, GenColumnVO.class);
    }
}
