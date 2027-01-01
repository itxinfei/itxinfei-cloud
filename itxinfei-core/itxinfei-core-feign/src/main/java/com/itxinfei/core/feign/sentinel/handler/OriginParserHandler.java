package com.itxinfei.core.feign.sentinel.handler;

import com.alibaba.csp.sentinel.adapter.spring.webmvc_v6x.callback.RequestOriginParser;
import jakarta.servlet.http.HttpServletRequest;
import com.itxinfei.core.auth.utils.ShieldUtil;
import com.itxinfei.core.util.constants.StringPool;

/**
 * 设置流控 来源
 *
 * @author itxinfei（心飞为你飞）
 */
public class OriginParserHandler implements RequestOriginParser {
    @Override
    public String parseOrigin(HttpServletRequest request) {
        try {
            return ShieldUtil.getClientCodeFromHeader();
        }catch (Exception e){
            return StringPool.EMPTY;
        }

    }
}
