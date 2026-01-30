package com.data.iotcontroller.service;

import com.data.iotcontroller.entity.IoTDataPacket;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.math.*;
import java.net.Socket;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RuleEngineService {
    private final JdbcTemplate jdbc;
    private final String host = "logstash";
//    private final String host = "localhost";
    private final int port = 5000;

    private static final int PRICE_WINDOW = 20;
    private static final int THRESHOLD_PRICE_ANOMALY = 30;
    private static final int THRESHOLD_AMOUNT_ANOMALY = 1000;

    @Transactional
    public void process(IoTDataPacket p) {
        UUID id = UUID.randomUUID();
        saveRaw(p, id);
        rulePriceAnomaly(p, id);
        ruleLargeVolume(p, id);
    }

    private void saveRaw(IoTDataPacket p, UUID id) {
        jdbc.update("INSERT INTO share_operations(id, operation_type, one_share_cost, share_amount, timestamp, stock_id) VALUES (?,?,?,?,?,?)",
                id, p.getOperationType(), p.getOperationCost(), p.getShareAmount(), p.getTimestamp(), p.getStockId());
    }

    // 1. Аномальная цена
    private void rulePriceAnomaly(IoTDataPacket p, UUID id) {
        BigDecimal avg = jdbc.queryForObject(
                "SELECT COALESCE(AVG(one_share_cost),0) FROM (SELECT so.one_share_cost FROM share_operations so WHERE so.stock_id = ? ORDER BY timestamp DESC LIMIT ?) t",
                BigDecimal.class, p.stockId, PRICE_WINDOW);
        if (avg != null && avg.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal cost = BigDecimal.valueOf(p.getOperationCost());
            BigDecimal dev = cost.subtract(avg).abs().divide(avg, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
            if (dev.compareTo(BigDecimal.valueOf(THRESHOLD_PRICE_ANOMALY)) > 0) {
//                try (Socket socket = new Socket(host, port);
//                     OutputStream outputStream = socket.getOutputStream();
//                     PrintWriter writer = new PrintWriter(outputStream, true)) {
//                    String logEntry = String.format(
//                            "{\"timestamp\":\"%s\", \"level\":\"INFO\"," +
//                                    " \"message\":\"This is a log message for %s\"," +
//                                    " \"stockId\":\"%s\", \"operationCost\":\"%s\", \"result\":\"%s\"}",
//                            Instant.now().toString(), "RULE-PROCESSOR",
//                            p.getStockId(), p.getOperationCost(), "Rule Price Anomaly triggered"
//                    );
//                    writer.println(logEntry);
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }

                jdbc.update("INSERT INTO price_anomalies(id, stock_id, share_cost, average_cost, deviation_percent, timestamp) VALUES(?,?,?,?,?,?)",
                        id, p.getStockId(), p.getOperationCost(), avg, dev, p.getTimestamp());
            }
        }
    }

    // 2. Крупный объём
    private void ruleLargeVolume(IoTDataPacket p, UUID id) {
        if (p.getShareAmount() > THRESHOLD_AMOUNT_ANOMALY) {
//            try (Socket socket = new Socket(host, port);
//                 OutputStream outputStream = socket.getOutputStream();
//                 PrintWriter writer = new PrintWriter(outputStream, true)) {
//                String logEntry = String.format(
//                        "{\"timestamp\":\"%s\", \"level\":\"INFO\"," +
//                                " \"message\":\"This is a log message for %s\"," +
//                                " \"stockId\":\"%s\", \"shareAmount\":\"%s\", \"result\":\"%s\"}",
//                        Instant.now().toString(), "RULE-PROCESSOR",
//                        p.getStockId(), p.getShareAmount(), "Rule Large Volume triggered"
//                );
//                writer.println(logEntry);
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
            jdbc.update("INSERT INTO large_volume_trades(id, stock_id, share_amount, timestamp) VALUES(?,?,?,?)",
                    id, p.getStockId(), p.getShareAmount(), p.getTimestamp());
        }
    }
}
