package com.urlshortener.service;

import com.urlshortener.event.ClickEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class ClickEventProducer {

    private static final String TOPIC = "url-clicks";

    private final KafkaTemplate<String, ClickEvent> kafkaTemplate;

    public ClickEventProducer(
            KafkaTemplate<String, ClickEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<SendResult<String, ClickEvent>> publish(
            ClickEvent event) {

        return kafkaTemplate.send(
                TOPIC,
                event.getShortCode(),
                event
        );
    }
}