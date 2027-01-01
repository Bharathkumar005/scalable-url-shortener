package com.urlshortener.service;

import com.urlshortener.entity.OutboxEvent;
import com.urlshortener.event.ClickEvent;
import com.urlshortener.repository.OutboxEventRepository;

import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final ClickEventProducer clickEventProducer;
    private final OutboxStatusService outboxStatusService;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            ClickEventProducer clickEventProducer,
            OutboxStatusService outboxStatusService) {

        this.outboxEventRepository = outboxEventRepository;
        this.clickEventProducer = clickEventProducer;
        this.outboxStatusService = outboxStatusService;
    }

    @Scheduled(fixedDelay = 5000)
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository
                        .findTop100ByStatusOrderByIdAsc("PENDING");

        for (OutboxEvent event : events) {

            ClickEvent clickEvent = new ClickEvent(
                    event.getEventId(),
                    event.getShortCode(),
                    event.getClickedAt(),
                    event.getEventType()
            );

            try {
                clickEventProducer.publish(clickEvent).get();

                outboxStatusService.markAsPublished(event);

                System.out.println(
                        "Published click event: " + event.getEventId()
                );

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
                return;

            } catch (Exception e) {

                System.err.println(
                        "Failed to publish event: " + event.getEventId()
                );

                e.printStackTrace();
            }
        }
    }

    @Transactional
    public void markAsPublished(OutboxEvent event) {
        event.markAsPublished();
        outboxEventRepository.save(event);
    }
}