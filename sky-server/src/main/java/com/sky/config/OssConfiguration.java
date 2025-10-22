package com.sky.config;

import com.sky.properties.AliOssProperties;
import com.sky.utils.AliOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * alioss配置类 用来生成AliOssUtil对象并交由IOC容器管理
 */
@Slf4j
@Configuration
public class OssConfiguration {
    @Autowired
    private AliOssProperties aliOssProperties;
    @Bean
    public AliOssUtil aliOssUtil() {
        log.info("初始化aliOssUtil对象");
        AliOssUtil aliOssUtil = new AliOssUtil(
                aliOssProperties.getEndpoint(),
                aliOssProperties.getAccessKeyId(),
                aliOssProperties.getAccessKeySecret(),
                aliOssProperties.getBucketName() );
        return aliOssUtil;
    }
}
