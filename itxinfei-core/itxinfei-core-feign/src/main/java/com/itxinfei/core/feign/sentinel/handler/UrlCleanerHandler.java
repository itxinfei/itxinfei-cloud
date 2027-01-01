package com.itxinfei.core.feign.sentinel.handler;

import com.alibaba.csp.sentinel.adapter.web.common.UrlCleaner;
import com.itxinfei.core.util.constants.StringPool;
import com.itxinfei.core.util.utils.Fc;

/**
 * 不做流控的URL去除
 *
 * @author itxinfei（心飞为你飞）
 */
public class UrlCleanerHandler implements UrlCleaner {

    @Override
    public String clean(String url) {
        if (Fc.equals(url,"/**")){
            return StringPool.EMPTY;
        }
        if (Fc.equals(url,"/error")){
            return StringPool.EMPTY;
        }
        return url;
    }

}
