package com.urlshortener.service;

import com.urlshortener.event.ClickEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ClickAnalyticsConsumer {

    @KafkaListener(topics = "url-clicks")
    public void consume(ClickEvent event) {

        System.out.println("Received click event!");
        System.out.println("Event ID: " + event.getEventId());
        System.out.println("Short Code: " + event.getShortCode());
        System.out.println("Clicked At: " + event.getClickedAt());
        System.out.println("Event Type: " + event.getEventType());
    }
}