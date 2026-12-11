package com.dangerarmy.loginregisterapp.service;

import com.dangerarmy.loginregisterapp.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisRateLimiter {

    private final StringRedisTemplate redisTemplate;

    public void rateLimiter(String key,int chances,Duration ttl){
        Long attempts = redisTemplate.opsForValue().increment(key);
        if(attempts == 1){
            redisTemplate.expire(key,ttl);
        }
        if(attempts > chances){
            throw new RateLimitExceededException("Too many failure requests, Slow down bro ⚆_⚆");
        }
    }

    public void checkIfBlocked(String key, int chances){
        String value = redisTemplate.opsForValue().get(key);
        if(value != null && Integer.parseInt(value) >= chances){
            throw new RateLimitExceededException("Too many failure requests, Slow down bro ⚆_⚆");
        }
    }

    public void recordFailure(String key, Duration ttl){
        Long attempts = redisTemplate.opsForValue().increment(key);
        if(attempts != null && attempts == 1){
            redisTemplate.expire(key, ttl);
        }
    }
}
