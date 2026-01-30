package com.data.iotcontroller.service;

import com.data.iotcontroller.entity.IoTDataPacket;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RuleProcessor {

    private final RuleEngineService service;
    private final ObjectMapper mapper;

    @RabbitListener(queues = "iotQueue")
    public void onMessage(@Payload byte[] body) {
        try {
            IoTDataPacket pkt = mapper.readValue(body, IoTDataPacket.class);
            log.info("Deserialized message: {}", pkt);
            service.process(pkt);
        } catch (Exception e) {
            log.error("Error processing message", e);
        }
    }
}
