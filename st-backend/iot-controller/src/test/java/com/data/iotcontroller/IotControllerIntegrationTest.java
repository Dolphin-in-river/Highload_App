package com.data.iotcontroller;

import com.data.iotcontroller.config.RabbitConfig;
import com.data.iotcontroller.entity.IoTDataPacket;
import com.data.iotcontroller.entity.ShareOperationEvent;
import com.data.iotcontroller.repository.ShareOperationEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class IotControllerIntegrationTest {

    @Container
    static RabbitMQContainer rabbit = new RabbitMQContainer("rabbitmq:3.13-alpine")
            .withReuse(true);

    @Container
    static MongoDBContainer mongo = new MongoDBContainer("mongo:6.0")
            .withReuse(true);

    @DynamicPropertySource
    static void dynamicProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.rabbitmq.host", rabbit::getHost);
        registry.add("spring.rabbitmq.port", rabbit::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbit::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbit::getAdminPassword);
        registry.add("spring.data.mongodb.uri", mongo::getReplicaSetUrl);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ShareOperationEventRepository repository;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RabbitAdmin rabbitAdmin;

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void whenPostMessage_thenSavedToMongoAndPublishedToRabbit() {
        long now = System.currentTimeMillis();
        IoTDataPacket packet = new IoTDataPacket(42, "SELL", 1234, 10, now);

        restTemplate.postForEntity("/api/messages", packet, Void.class);

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    List<ShareOperationEvent> events = repository.findByStockIdAndTimestampBetween(
                            packet.getStockId(), now - 1000, now + 1000);
                    assertThat(events)
                            .as("Event for stockId=" + packet.getStockId() + " should be saved")
                            .isNotEmpty();
                    ShareOperationEvent saved = events.get(0);
                    assertThat(saved.getOperationType()).isEqualTo(packet.getOperationType());
                    assertThat(saved.getOperationCost()).isEqualTo(packet.getOperationCost());
                    assertThat(saved.getShareAmount()).isEqualTo(packet.getShareAmount());
                });

        rabbitAdmin.declareQueue(new Queue(RabbitConfig.QUEUE_NAME, true));

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> {
                    org.springframework.amqp.core.Message msg = rabbitTemplate.receive(RabbitConfig.QUEUE_NAME, 1000);
                    assertThat(msg)
                            .as("Message in queue " + RabbitConfig.QUEUE_NAME + " not found")
                            .isNotNull();
                    IoTDataPacket received = mapper.readValue(msg.getBody(), IoTDataPacket.class);
                    assertThat(received.getStockId()).isEqualTo(packet.getStockId());
                    assertThat(received.getOperationType()).isEqualTo(packet.getOperationType());
                    assertThat(received.getOperationCost()).isEqualTo(packet.getOperationCost());
                    assertThat(received.getShareAmount()).isEqualTo(packet.getShareAmount());
                    assertThat(received.getTimestamp()).isEqualTo(packet.getTimestamp());
                });
    }
}
