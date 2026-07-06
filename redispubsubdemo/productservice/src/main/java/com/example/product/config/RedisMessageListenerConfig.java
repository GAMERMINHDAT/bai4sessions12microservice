package com.example.product.config;

import com.example.product.subscriber.PromotionUpdateSubscriber;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

@Configuration
@RequiredArgsConstructor
public class RedisMessageListenerConfig {

    private final PromotionUpdateSubscriber promotionUpdateSubscriber;

    @Value("${redis.channel.promotion-updates}")
    private String channel;

    @Bean
    public RedisMessageListenerContainer redisContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);

        // Đăng ký listener cho channel
        container.addMessageListener(
                new MessageListenerAdapter(promotionUpdateSubscriber),
                new ChannelTopic(channel)
        );

        return container;
    }
}