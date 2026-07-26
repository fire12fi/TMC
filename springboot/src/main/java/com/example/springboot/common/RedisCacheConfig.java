package com.example.springboot.common;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.*;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheConfiguration redisCacheConfiguration() {
        // JSON 序列化配置：让 Redis 里存的不是乱码，而是 JSON
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        objectMapper.activateDefaultTyping(
                LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL
        );

        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(objectMapper);

        return RedisCacheConfiguration.defaultCacheConfig()
                // 默认缓存 30 分钟
                .entryTtl(Duration.ofMinutes(30))
                // key 使用字符串序列化
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer())
                )
                // value 使用 JSON 序列化
                .serializeValuesWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(serializer)
                )
                // 不缓存 null，避免无意义缓存
                .disableCachingNullValues();
    }

    @Bean
    public RedisCacheManagerBuilderCustomizer redisCacheManagerBuilderCustomizer() {
        return builder -> {
            Map<String, RedisCacheConfiguration> configMap = new HashMap<>();

            // 商品详情缓存：时间可以长一点
            configMap.put("goodsDetail",
                    redisCacheConfiguration().entryTtl(Duration.ofMinutes(30)));

            // 商品分页缓存：变化可能更频繁，时间短一点
            configMap.put("goodsPage",
                    redisCacheConfiguration().entryTtl(Duration.ofMinutes(10)));

            // 热销、新品榜单缓存：5 分钟即可
            configMap.put("goodsRank",
                    redisCacheConfiguration().entryTtl(Duration.ofMinutes(5)));

            builder.withInitialCacheConfigurations(configMap);
        };
    }
}