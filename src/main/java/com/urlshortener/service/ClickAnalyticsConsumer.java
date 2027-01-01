package com.urlshortener.service;

import com.urlshortener.event.ClickEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class ClickAnalyticsConsumer {

    private final ClickEventProcessingService processingService;

    public ClickAnalyticsConsumer(
            ClickEventProcessingService processingService) {

        this.processingService = processingService;
    }

    @KafkaListener(topics = "url-clicks")
    public void consume(ClickEvent event) {

        boolean isNew =
                processingService.processIfNew(event.getEventId());

        if (!isNew) {
            System.out.println(
                    "Duplicate event ignored: " + event.getEventId()
            );
            return;
        }

        System.out.println("Received new click event!");
        System.out.println("Event ID: " + event.getEventId());
        System.out.println("Short Code: " + event.getShortCode());
        System.out.println("Clicked At: " + event.getClickedAt());
        System.out.println("Event Type: " + event.getEventType());
    }
}
