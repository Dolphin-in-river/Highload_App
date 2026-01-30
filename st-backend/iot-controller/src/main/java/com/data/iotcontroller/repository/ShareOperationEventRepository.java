package com.data.iotcontroller.repository;

import com.data.iotcontroller.entity.ShareOperationEvent;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ShareOperationEventRepository extends MongoRepository<ShareOperationEvent, String> {
    List<ShareOperationEvent> findByStockIdAndTimestampBetween(Integer stockId, long start, long end);
}
