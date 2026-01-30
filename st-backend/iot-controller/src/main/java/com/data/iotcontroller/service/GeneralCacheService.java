package com.data.iotcontroller.service;

import com.data.iotcontroller.entity.ShareOperationEvent;
import com.data.iotcontroller.repository.ShareOperationEventRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.time.Duration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class GeneralCacheService {
    private final ShareOperationEventRepository shareOperationEventRepository;
    private final JedisPool jedisPool;
    private final ObjectMapper objectMapper;

    private static final int CACHE_TTL_SECONDS = (int) Duration.ofMinutes(1).getSeconds();


    public Map<String, Integer> getStats(Integer stockId, long start, long end) {
        String key = "user:" + stockId + ":stats";
        Map<String, Integer> result = new HashMap<>();
        try (Jedis jedis = jedisPool.getResource()) {
            String cached = jedis.get(key);
            if (cached != null) {
                return objectMapper.readValue(
                        cached,
                        new TypeReference<Map<String, Integer>>() {
                        }
                );
            }
            List<ShareOperationEvent> list = shareOperationEventRepository.findByStockIdAndTimestampBetween(stockId, start, end);
            int min = list.stream().mapToInt(ShareOperationEvent::getOperationCost).min().orElse(0);
            int max = list.stream().mapToInt(ShareOperationEvent::getOperationCost).max().orElse(0);
            result = Map.of("min", min, "max", max);
            String json = objectMapper.writeValueAsString(result);
            jedis.setex(key, CACHE_TTL_SECONDS, json);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }
}
