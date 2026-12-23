package com.itxinfei.core.log.listener;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggerContextListener;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import com.itxinfei.core.log.property.ItxinfeiLogProperties;
import com.itxinfei.core.util.constants.ItxinfeiConstants;
import com.itxinfei.core.util.utils.Fc;
import com.itxinfei.core.util.utils.StringUtil;

import java.util.Properties;

/**
 * @Author 心飞为你飞
 * @Date 2022/1/17 0017 21:32
 */
public class LoggerStartupListener extends ContextAwareBase
        implements LoggerContextListener, LifeCycle {

    protected boolean started = false;

    @Override
    public boolean isResetResistant() {
        return false;
    }

    @Override
    public void onStart(LoggerContext context) {
    }

    @Override
    public void onReset(LoggerContext context) {

    }

    @Override
    public void onStop(LoggerContext context) {

    }

    @Override
    public void onLevelChange(Logger logger, Level level) {

    }

    @Override
    public void start() {
        if (started) {
            return;
        }

        Context context = getContext();
        if (StringUtil.contains(context.getProperty("mode"), ItxinfeiLogProperties.LogGenre.elk.name()) && Fc.isBlank(context.getProperty("log.elk.destination"))){
            throw new LogbackException("itxinfei.log.elk.destination 配置为空");
        }

        Properties props = System.getProperties();

        context.putProperty("version", ItxinfeiConstants.ITXINFEI_VESION);
        context.putProperty("appName", props.getProperty("itxinfei.applicationName"));

        started = true;
    }

    @Override
    public void stop() {
        started = false;
    }

    @Override
    public boolean isStarted() {
        return started;
    }
}
