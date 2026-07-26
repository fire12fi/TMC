package com.example.springboot.common;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 跨域跨配置类：解决跨域资源共享（CORS）配置
 * 作用：解决前后端分离架构中，前端页面与后端接口不在同一域名下时的跨域访问问题
 *
 * @Configuration：标识该类为Spring配置类，会被Spring自动扫描并加载
 */
@Configuration
public class CorsConfig {

    // 当前跨域请求最大有效时长（单位：秒），这里默认设置为1天（24*60*60秒）
    // 用于指定预检请求（OPTIONS请求）的缓存时间，过期前无需再次发送预检请求
    private static final long MAX_AGE = 24 * 60 * 60;

    /**
     * 创建CORS过滤器Bean，用于处理跨域请求
     * Spring会将该Bean注册到过滤器链中，对所有请求进行跨域校验
     *
     * @Bean：将方法返回的对象注册为Spring容器中的Bean
     * @return CorsFilter 跨域过滤器实例
     *
     */
    public CorsConfig() {
        System.out.println("===== CorsConfig 跨域配置类已被Spring加载 =====");
    }
    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE) // 让跨域过滤器优先执行
    public CorsFilter corsFilter() {
        // 创建基于URL的跨域配置源
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 创建跨域配置对象
        CorsConfiguration corsConfiguration = new CorsConfiguration();

        // 1. 允许的源（关键：改用originPattern，兼容credentials=true）
        // 生产环境建议替换为具体前端域名：http://localhost:8080
        corsConfiguration.addAllowedOriginPattern("*");

        // 2. 允许携带凭证（关键！上传请求带token，必须开启）
        corsConfiguration.setAllowCredentials(true);

        // 3. 允许的请求头（包括自定义的token头）
        corsConfiguration.addAllowedHeader("*");

        // 4. 允许的HTTP方法（包含OPTIONS预请求）
        corsConfiguration.addAllowedMethod("*");

        // 5. 预检请求缓存时长
        corsConfiguration.setMaxAge(MAX_AGE);

        // 为所有接口注册跨域配置
        source.registerCorsConfiguration("/**", corsConfiguration);

        // 返回CORS过滤器
        return new CorsFilter(source);
    }
}
