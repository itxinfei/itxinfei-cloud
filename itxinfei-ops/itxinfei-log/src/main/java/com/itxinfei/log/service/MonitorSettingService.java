package com.itxinfei.log.service;

import com.alibaba.fastjson2.JSONArray;
import com.itxinfei.core.dbs.service.BaseService;
import com.itxinfei.log.dbs.entity.LogMonitorParam;
import com.itxinfei.log.dbs.entity.LogMonitorSetting;

import java.util.List;
import java.util.Map;

/**
 * @author itxinfei（心飞为你飞）
 */
public interface MonitorSettingService extends BaseService<LogMonitorSetting> {

    /**
     * 保存设置
     * @author itxinfei（心飞为你飞）
     * @param setting
     * @return boolean
     */
    @Override
    boolean save(LogMonitorSetting setting);

    /**
     * 保存请求参数
     * @author itxinfei（心飞为你飞）
     * @param server
     * @param path
     * @param method
     * @param settingParams
     * @return java.lang.Boolean
     */
    Boolean saveParams(String server, String path, String method, List<LogMonitorParam> settingParams);

    /**
     * 删除不存在的配置
     * @author itxinfei（心飞为你飞）
     * @param server
     * @param restFulInfo
     * @param restFulTags
     * @return void
     */
    void deleteSetting(String server, Map<String, Object> restFulInfo, JSONArray restFulTags);

    /**
     * 获取一个地址配置
     * @author itxinfei（心飞为你飞）
     * @param name
     * @param tags
     * @param url
     * @param method
     * @return boolean
     */
    LogMonitorSetting getSetting(String name, List<String> tags, String url, String method);

    /**
     * 获取一个接口的配置
     * itxinfei（心飞为你飞）
     * @param setting
     * @return com.itxinfei.itxinfei.dbs.entity.TbLogMonitorSetting
     **/
    LogMonitorSetting getOneSetting(LogMonitorSetting setting);

    /**
     * 查询一个监控地址的所有参数
     * itxinfei（心飞为你飞）
     * @param server
     * @param url
     * @return java.util.List<com.itxinfei.itxinfei.dbs.entity.TbLogMonitorSettingParam>
     **/
    List<LogMonitorParam> queryParamByPath(String server, String url);
}
