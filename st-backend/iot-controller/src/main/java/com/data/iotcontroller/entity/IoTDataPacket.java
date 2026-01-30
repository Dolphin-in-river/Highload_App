package com.data.iotcontroller.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_DEFAULT)
@NoArgsConstructor
@Data
@AllArgsConstructor
public class IoTDataPacket {
    @JsonProperty("stockId")
    public int stockId;
    @JsonProperty("operationType")
    public String operationType;
    @JsonProperty("operationCost")
    public int operationCost;
    @JsonProperty("shareAmount")
    public int shareAmount;
    @JsonProperty("timestamp")
    public long timestamp;
}
