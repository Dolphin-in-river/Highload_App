package com.data.iotcontroller.controller;

import com.data.iotcontroller.service.GeneralCacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import com.data.iotcontroller.entity.ShareOperationEvent;
import com.data.iotcontroller.repository.ShareOperationEventRepository;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/data")
@RequiredArgsConstructor
//@CrossOrigin(origins = "http://localhost:5174")
@CrossOrigin(origins = "http://iot-controller:5174")
public class RuleDataController {
    private final ShareOperationEventRepository repo;
    private final JdbcTemplate jdbc;
    private final GeneralCacheService generalCacheService;

    @GetMapping("/anomalies")
    public List<Map<String, Object>> getAnomalies() {
        return jdbc.queryForList("SELECT * FROM price_anomalies ORDER BY timestamp DESC");
    }

    @GetMapping("/large")
    public List<Map<String, Object>> getLargeTrades() {
        return jdbc.queryForList("SELECT * FROM large_volume_trades ORDER BY timestamp DESC");
    }

    @GetMapping("/history")
    public List<ShareOperationEvent> getHistory(
            @RequestParam Integer stockId,
            @RequestParam long start,
            @RequestParam long end) {
        return repo.findByStockIdAndTimestampBetween(stockId, start, end);
    }

    @GetMapping("/stats")
    public Map<String, Integer> getStats(
            @RequestParam Integer stockId,
            @RequestParam long start,
            @RequestParam long end) {
//        List<ShareOperationEvent> list = repo.findByStockIdAndTimestampBetween(stockId, start, end);
//        int min = list.stream().mapToInt(ShareOperationEvent::getOperationCost).min().orElse(0);
//        int max = list.stream().mapToInt(ShareOperationEvent::getOperationCost).max().orElse(0);
//        return Map.of("min", min, "max", max);
        return generalCacheService.getStats(stockId, start, end);
    }
}
