package com.itxinfei.core.log.apm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * @author itxinfei（心飞为你飞）
 * @date 2023/11/21 0:22
 * @description
 */
@Data
@ConfigurationProperties("itxinfei.skywalking.apm")
public class SkywalkingApmProperties {

    private boolean enable = true;

    private List<String> excludes = new ArrayList<>();

}
