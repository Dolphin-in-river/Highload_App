package com.data.iotcontroller.controller;

import com.data.iotcontroller.entity.IoTDataPacket;
import com.data.iotcontroller.entity.ShareOperationEvent;
import com.data.iotcontroller.repository.ShareOperationEventRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.Instant;
import java.util.Random;


@RestController
@RequestMapping("/api/messages")
@Slf4j
public class IotControllerRest {

    @Autowired
    private ShareOperationEventRepository shareOperationEventRepository;

    @Autowired
    private RabbitTemplate amqpTemplate;

    @PostMapping
    public void receive(@RequestBody IoTDataPacket packet) {
        Random random = new Random();
        packet.setStockId(random.nextInt(999999));
        shareOperationEventRepository.save(new ShareOperationEvent(packet));
//        String host = "logstash";
//        int port = 5000;
//
//        try (Socket socket = new Socket(host, port);
//             OutputStream outputStream = socket.getOutputStream();
//             PrintWriter writer = new PrintWriter(outputStream, true)) {
//
//            String logEntry = String.format(
//                    "{\"timestamp\":\"%s\", \"level\":\"INFO\", \"message\":\"This is a log message from %s\", \"stockId\":\"%s\"," +
//                            " \"operationCost\":\"%s\", \"shareAmount\":\"%s\"}",
//                    Instant.now().toString(), "IOT-CONTROLLER", packet.getStockId(), packet.getOperationCost(), packet.getShareAmount()
//            );
//            writer.println(logEntry);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
        amqpTemplate.convertAndSend("iotExchange", "iotKey", packet);
    }
}
