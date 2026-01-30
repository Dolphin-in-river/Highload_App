package com.data.iotcontroller.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Data
@Table(name="price_anomalies")
public class PriceAnomaly {
    @Id
    public UUID id;
    public int stockId;
    public int shareCost;
    public BigDecimal averageCost;
    public BigDecimal deviationPercent;
    public long timestamp;
}
