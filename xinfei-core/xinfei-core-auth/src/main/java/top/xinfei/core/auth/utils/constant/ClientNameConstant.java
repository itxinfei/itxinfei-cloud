package top.xinfei.core.auth.utils.constant;

import cn.hutool.core.exceptions.UtilException;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.utils.ClassUtil;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.ReflectUtil;

import java.util.Set;

/**
 * @author mr.g
 * @date 2024/4/30 5:03 PM
 */
public interface ClientNameConstant {

    String XINFEI_SYSTEM = "xinfei-system";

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

    default String getXinfeiSystem() {
        return XINFEI_SYSTEM;
    }

}
