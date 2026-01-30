package com.data.simulator.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@NoArgsConstructor
@Data
@AllArgsConstructor
public class IoTDataPacket implements Serializable {
    private int stockId;
    private String operationType;
    private int operationCost;
    private int shareAmount;
    private long timestamp;
}
