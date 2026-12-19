package com.itxinfei.core.dbs.config.annotation;

import java.lang.annotation.*;

/**
 * @author itxinfei
 */
@Target({ ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface NoSqlLog {

}
