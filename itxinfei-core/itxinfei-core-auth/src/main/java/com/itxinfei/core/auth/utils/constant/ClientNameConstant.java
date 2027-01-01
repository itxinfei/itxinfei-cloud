package com.itxinfei.core.auth.utils.constant;

import cn.hutool.core.exceptions.UtilException;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.utils.ClassUtil;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.ReflectUtil;

import java.util.Set;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2024/4/30 5:03 PM
 */
public interface ClientNameConstant {

    String ITXINFEI_SYSTEM = "itxinfei-system";

    static ClientNameConstant getInstance(){
        Set<Class<?>> set = ClassUtil.scanPackageBySuper(StringPool.EMPTY, ClientNameConstant.class);
        if (Fc.isEmpty(set)){
            return new ClientNameConstant() {};
        }

        return set.stream().map(clz->{
            try {
                return (ClientNameConstant) ReflectUtil.newInstance(clz);
            } catch (UtilException e){
                return null;
            }
        }).filter(Fc::notNull).findFirst().get();
    }

    default String getItxinfeiSystem() {
        return ITXINFEI_SYSTEM;
    }

}
