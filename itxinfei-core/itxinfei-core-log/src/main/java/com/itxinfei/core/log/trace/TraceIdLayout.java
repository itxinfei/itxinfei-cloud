package com.itxinfei.core.log.trace;

import lombok.NoArgsConstructor;
import org.apache.skywalking.apm.toolkit.log.logback.v1.x.TraceIdPatternLogbackLayout;

/**
 * traceId设置
 *
 * @author itxinfei（心飞为你飞）
 * @date 2025-7-16 21:53
 * @description
 */
@NoArgsConstructor
public class TraceIdLayout extends TraceIdPatternLogbackLayout {

    static {
        defaultConverterMap.put("traceId", TraceIdPatternConverter.class.getName());
    }

}
