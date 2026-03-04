package com.bank.accountservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String CLIENT_EXCHANGE = "client.exchange";
    public static final String ACCOUNT_QUEUE = "account.client.queue";
    public static final String CLIENT_ROUTING_KEY = "client.routing.key";

    @Bean
    public DirectExchange clientExchange() {
        return new DirectExchange(CLIENT_EXCHANGE);
    }

    @Bean
    public Queue accountClientQueue() {
        return QueueBuilder.durable(ACCOUNT_QUEUE).build();
    }

    @Bean
    public Binding accountClientBinding(Queue accountClientQueue, DirectExchange clientExchange) {
        return BindingBuilder.bind(accountClientQueue).to(clientExchange).with(CLIENT_ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        return template;
    }
}
