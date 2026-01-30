package com.data.iotcontroller.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@NoArgsConstructor
@Data
@AllArgsConstructor
@Document(collection = "shareOperationEvent")
public class ShareOperationEvent {
    @Id private String id;
    private int stockId;
    private String operationType;
    private int operationCost;
    private int shareAmount;
    private long timestamp;
    public ShareOperationEvent(IoTDataPacket p) {
        this.stockId = p.getStockId();
        this.operationType = p.getOperationType();
        this.operationCost = p.getOperationCost();
        this.shareAmount = p.getShareAmount();
        this.timestamp = p.getTimestamp();
    }
}
