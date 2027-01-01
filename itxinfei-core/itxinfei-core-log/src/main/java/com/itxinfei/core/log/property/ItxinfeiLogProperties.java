package com.itxinfei.core.log.property;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 日志配置
 *
 * @author itxinfei（心飞为你飞）
 * @date 2022/1/17 0017 21:46
 */
@Data
@ConfigurationProperties(prefix = "itxinfei.log")
public class ItxinfeiLogProperties {

    /**
     * 日志输出方式
     * <br/>
     * 多个逗号分割
     */
    private String mode;

    /**
     * ELK配置
     */
    private Elk elk = new Elk();
    /**
     * 文件配置
     */
    private File file = new File();

    /**
     * 文件配置
     */
    private Skywalking skywalking = new Skywalking();

    /**
     * 接口请求日志配置
     */
    private Request request = new Request();

    @Data
    public static class Request {
        /**
         * 是否开启接口请求日志
         */
        private boolean enable = true;

        /**
         * 排除的路径，支持通配符，eg: /actuator/**
         */
        private List<String> excludes = new ArrayList<>();
    }

    @Data
    public static class Skywalking {
        /**
         * 日志输出格式
         */
        private String pattern;
    }

    @Data
    public static class File {

        /**
         * INFO日志打印方式
         * <br/>
         * <p>warn:打印info、warn级别</p>
         * <p>info:打印info</p>
         * <p>threshold:打印info以下所有日志</p>
         **/
        private String info;
        /**
         * 文件路径
         */
        private String base;

        /**
         * 日志保留天数
         */
        private int historyDay;
        /**
         * 日志输出格式
         */
        private String pattern;
    }

    @Data
    public static class Elk {
        /**
         * elk logstash地址 eg:127.0.0.1:9001
         */
        private String destination;
    }

    public enum LogGenre {
        /**
         * 文件
         */
        file,
        /**
         * skywalking
         */
        skywalking,
        /**
         * elk
         */
        elk
    }
}
