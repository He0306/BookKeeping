package com.hc.config;

import com.alibaba.druid.spring.boot3.autoconfigure.DruidDataSourceBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * @author: 何超
 * @date: 2023-07-03 09:29
 * @description: druid配置类
 * 使用 druid-spring-boot-3-starter 自动配置
 * 配置在 application.yml 中
 */
@Configuration
public class DruidConfig {

    private static final Logger logger = LoggerFactory.getLogger(DruidConfig.class);

    @Bean
    @ConfigurationProperties(prefix = "spring.datasource.druid")
    public DataSource dataSource() {
        logger.info("Druid数据源初始化完成");
        return DruidDataSourceBuilder.create().build();
    }
}
