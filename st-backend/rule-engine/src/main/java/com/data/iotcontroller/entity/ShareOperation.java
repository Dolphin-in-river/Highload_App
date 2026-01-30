package com.data.iotcontroller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "share_operations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShareOperation {
    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "stock_id", nullable = false)
    private int stockId;

    @Column(name = "operation_type", length = 4, nullable = false)
    private String operationType;

    @Column(name = "one_share_cost", nullable = false)
    private int oneShareCost;

    @Column(name = "share_amount", nullable = false)
    private int shareAmount;

    @Column(nullable = false)
    private long timestamp;
}
