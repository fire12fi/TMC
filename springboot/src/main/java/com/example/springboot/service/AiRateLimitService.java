package com.example.springboot.service;

import com.example.springboot.exception.ServiceException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AiRateLimitService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void checkLimit(Integer userId) {
        String minute = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"));
        String key = "ai:chat:limit:" + userId + ":" + minute;

        Long count = stringRedisTemplate.opsForValue().increment(key);

        if (count != null && count == 1) {
            stringRedisTemplate.expire(key, Duration.ofMinutes(1));
        }

        if (count != null && count > 10) {
            throw new ServiceException("429", "AI助手请求过于频繁，请稍后再试");
        }
    }
}