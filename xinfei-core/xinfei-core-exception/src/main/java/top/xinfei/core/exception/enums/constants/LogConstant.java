package top.xinfei.core.exception.enums.constants;

import cn.hutool.core.exceptions.UtilException;
import top.xinfei.core.util.constants.StringPool;
import top.xinfei.core.util.utils.ClassUtil;
import top.xinfei.core.util.utils.Fc;
import top.xinfei.core.util.utils.ReflectUtil;

import java.util.Set;

/**
 * @author mr.g
 * @date 2024/4/30 4:38 PM
 */
public interface LogConstant {

    String XINFEI_LOG = "xinfei-log";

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

    default String getXinfeiLog() {
        return XINFEI_LOG;
    }
}
