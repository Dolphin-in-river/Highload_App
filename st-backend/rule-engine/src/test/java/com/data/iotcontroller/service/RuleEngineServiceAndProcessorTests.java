package com.data.iotcontroller.service;

import com.data.iotcontroller.entity.IoTDataPacket;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RuleEngineServiceAndProcessorTests {

    @Mock
    private JdbcTemplate jdbc;

    @InjectMocks
    private RuleEngineService engineService;

    @InjectMocks
    private RuleProcessor processor;

    private ObjectMapper mapper;

    @Captor
    private ArgumentCaptor<UUID> uuidCaptor;

    @BeforeEach
    void setUp() {
        mapper = new ObjectMapper();
    }

    @Test
    void process_noAnomalies_whenAvgZeroAndSmallVolume() {
        IoTDataPacket p = new IoTDataPacket(1, "BUY", 100, 500, 1622520000L);
        when(jdbc.queryForObject(anyString(), eq(BigDecimal.class), eq(p.getStockId()), eq(20)))
                .thenReturn(BigDecimal.ZERO);

        engineService.process(p);

        // Raw insert
        verify(jdbc).update(
                eq("INSERT INTO share_operations(id, operation_type, one_share_cost, share_amount, timestamp, stock_id) VALUES (?,?,?,?,?,?)"),
                uuidCaptor.capture(),
                eq(p.getOperationType()),
                eq(p.getOperationCost()),
                eq(p.getShareAmount()),
                eq(p.getTimestamp()),
                eq(p.getStockId())
        );
        // No anomalies
        verify(jdbc, never()).update(startsWith("INSERT INTO price_anomalies"), any(), any(), any(), any(), any(), any());
        verify(jdbc, never()).update(startsWith("INSERT INTO large_volume_trades"), any(), any(), any(), any());
    }

    @Test
    void process_triggersLargeVolume_whenAmountExceedsThreshold() {
        IoTDataPacket p = new IoTDataPacket(3, "BUY", 80, 2000, 1622520002L);
        when(jdbc.queryForObject(anyString(), eq(BigDecimal.class), eq(p.getStockId()), eq(20)))
                .thenReturn(BigDecimal.ZERO);

        engineService.process(p);

        verify(jdbc).update(startsWith("INSERT INTO share_operations"), any(), any(), any(), any(), any(), any());
        verify(jdbc, never()).update(startsWith("INSERT INTO price_anomalies"), any(), any(), any(), any(), any(), any());
        // Large volume
        verify(jdbc).update(
                eq("INSERT INTO large_volume_trades(id, stock_id, share_amount, timestamp) VALUES(?,?,?,?)"),
                uuidCaptor.capture(),
                eq(p.getStockId()),
                eq(p.getShareAmount()),
                eq(p.getTimestamp())
        );
    }

    @Test
    void process_triggersBothAnomalies_whenBothConditionsMet() {
        IoTDataPacket p = new IoTDataPacket(4, "SELL", 200, 2000, 1622520003L);
        BigDecimal avgCost = BigDecimal.valueOf(100);
        when(jdbc.queryForObject(anyString(), eq(BigDecimal.class), eq(p.getStockId()), eq(20)))
                .thenReturn(avgCost);

        engineService.process(p);

        verify(jdbc).update(startsWith("INSERT INTO share_operations"), any(), any(), any(), any(), any(), any());
        verify(jdbc).update(startsWith("INSERT INTO price_anomalies"), any(), any(), any(), any(), any(), any());
        verify(jdbc).update(startsWith("INSERT INTO large_volume_trades"), any(), any(), any(), any());
    }
}
