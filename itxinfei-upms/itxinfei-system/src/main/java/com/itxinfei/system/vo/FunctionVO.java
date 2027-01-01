package com.itxinfei.system.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import com.itxinfei.system.dbs.entity.function.CoreFunction;

/**
 * 菜单返回视图
 * 
 * @author itxinfei（心飞为你飞）
 */
@Data
public class FunctionVO extends CoreFunction {

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private Boolean hasChildren;

}
