package com.data.iotcontroller.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Декларирует очередь и регистрирует RabbitAdmin, чтобы она
 * автоматически создалась в брокере до старта listener’ов.
 */
@Configuration
public class AmqpConfig {

    public static final String IOT_QUEUE = "iotQueue";

    @Bean
    public Queue iotQueue() {
        // durable=true — очередь переживёт перезапуски RabbitMQ
        return QueueBuilder.durable(IOT_QUEUE).build();
    }

    /**
     * RabbitAdmin проходит по всем AMQP-бинам (Queue, Exchange, Binding)
     * и выполняет необходимые declare-операции при запуске приложения.
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }
}
