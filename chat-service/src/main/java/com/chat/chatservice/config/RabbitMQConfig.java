package com.chat.chatservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public TopicExchange chatExchange() {
        return new TopicExchange("chat.exchange");
    }

    @Bean
    public Queue userSyncQueue() {
        return new Queue("user.sync.queue");
    }

    @Bean
    public Binding userSyncBinding(Queue userSyncQueue, TopicExchange chatExchange) {
        return BindingBuilder.bind(userSyncQueue).to(chatExchange).with("user.registered");
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}