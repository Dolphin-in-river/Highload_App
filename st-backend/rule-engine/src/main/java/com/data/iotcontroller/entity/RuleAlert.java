package com.data.iotcontroller.entity;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;

@Getter
@Document(collection = "alerts")
public class RuleAlert implements Serializable {
    @Id
    private String id;
    @Setter
    private int deviceId;
    @Setter
    private long timestamp;
    @Setter
    private String rule;

}
