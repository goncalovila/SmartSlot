package ua.ies.smartslot.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String OCCUPANCY_QUEUE = "occupancy.updates";
    public static final String OCCUPANCY_EXCHANGE = "occupancy.exchange";
    public static final String OCCUPANCY_ROUTING_KEY = "occupancy.updates";

    public static final String PARKING_CONFIG_EXCHANGE = "config.exchange";
    public static final String PARKING_STRUCTURE_ROUTING_KEY = "structure.changed";

    @Bean
    public Queue occupancyQueue() {
        return new Queue(OCCUPANCY_QUEUE, true);
    }

    @Bean
    public TopicExchange occupancyExchange() {
        return new TopicExchange(OCCUPANCY_EXCHANGE, true, false);
    }

    @Bean
    public Binding occupancyBinding() {
        return BindingBuilder
                .bind(occupancyQueue())
                .to(occupancyExchange())
                .with(OCCUPANCY_ROUTING_KEY);
    }

    @Bean
    public TopicExchange parkingConfigExchange() {
        return new TopicExchange(PARKING_CONFIG_EXCHANGE, true, false);
    }
    
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}