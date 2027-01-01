package com.itxinfei.core.exception.enums.constants;

import cn.hutool.core.exceptions.UtilException;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.utils.ClassUtil;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.ReflectUtil;

import java.util.Set;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024/4/30 4:38 PM
 */
public interface LogConstant {

    String ITXINFEI_LOG = "itxinfei-log";

    static LogConstant getInstance(){
        Set<Class<?>> set = ClassUtil.scanPackageBySuper(StringPool.EMPTY, LogConstant.class);
        if (Fc.isEmpty(set)){
            return new LogConstant() {};
        }

        return set.stream().map(clz->{
            try {
                return (LogConstant) ReflectUtil.newInstance(clz);
            } catch (UtilException e){
                return null;
            }
        }).filter(Fc::notNull).findFirst().get();
    }

    default String getItxinfeiLog() {
        return ITXINFEI_LOG;
    }
}
