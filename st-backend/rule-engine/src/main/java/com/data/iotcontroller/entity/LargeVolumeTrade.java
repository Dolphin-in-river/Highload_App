package com.data.iotcontroller.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
@Table(name = "large_volume_trades")
public class LargeVolumeTrade {
    @Id
    public UUID id;
    public int stockId;
    public int shareAmount;
    public long timestamp;
}
