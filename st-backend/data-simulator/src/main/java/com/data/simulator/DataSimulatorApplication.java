package com.data.simulator;

import com.data.simulator.entity.IoTDataPacket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Random;


@SpringBootApplication
@Slf4j
public class DataSimulatorApplication implements CommandLineRunner {

    private final WebClient client;

    public DataSimulatorApplication(WebClient client) {
        this.client = client;
    }

    public static void main(String[] args) {
        SpringApplication.run(DataSimulatorApplication.class, args);
    }

    @Override
    public void run(String... args) {
//        int stockCount = 25;
//        int messagesPerSecond = 1;
//        Random rnd = new Random();
//
//        Flux.interval(Duration.ofMillis(1000 / messagesPerSecond))
//                .flatMap(t -> Flux.range(1, stockCount))
//                .map(id -> {
//                    IoTDataPacket p = new IoTDataPacket();
//                    p.setStockId(id);
//                    p.setOperationType(rnd.nextBoolean() ? "BUY" : "SELL");
//                    p.setOperationCost(10 + rnd.nextInt(91));
//                    p.setShareAmount(1 + rnd.nextInt(100));
//                    p.setTimestamp(System.currentTimeMillis());
//                    if (rnd.nextInt(77) % 13 == 0) {
//                        // Аномальное кол-во акций в пакете
//                        p.setShareAmount(p.getShareAmount() + 10 * rnd.nextInt(10));
//                    }
//                    if (rnd.nextInt(88) % 14 == 0) {
//                        // Аномальная цена акции в пакете
//                        p.setOperationCost((int) (p.getOperationCost() * (1 + Math.random())));
//                    }
//                    return p;
//                })
//                .flatMap(packet -> client.post()
//                        .uri("http://iot-controller:8082/api/messages")
////                                .uri("http://localhost:8082/api/messages")
//                                .bodyValue(packet)
//                                .retrieve()
//                                .toBodilessEntity()
//                                .doOnError(e -> log.error("Error sending: {}", e.getMessage()))
//                                .onErrorResume(e -> Mono.empty())
//                )
//                .subscribe();
    }
}
